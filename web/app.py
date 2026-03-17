import sys
import os

from fastapi import FastAPI
from fastapi.responses import HTMLResponse, FileResponse
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware
import uvicorn

# Ensure src is in python path
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from src.database.connection import engine, Base
# Import models to register tables with SQLAlchemy
import src.database.models

from web.routers import auth, admin, patients, records, practitioners, analysis, sync, system, files, prescription, permissions

# Create tables if they don't exist
# Note: In production, use Alembic for migrations
try:
    Base.metadata.create_all(bind=engine)
except Exception as e:
    print(f"Warning: Could not connect to database to create tables. Please ensure PostgreSQL is running. Error: {e}")

app = FastAPI(title="中医脉象九宫格OCR识别系统")

def parse_cors_origins() -> list[str]:
    default_origins = [
        "http://localhost:5173",
        "http://localhost:3000",
        "http://localhost:8000",
    ]
    raw = os.getenv("CORS_ALLOW_ORIGINS", "")
    if not raw.strip():
        return default_origins
    return [origin.strip() for origin in raw.split(",") if origin.strip()]

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=parse_cors_origins(),
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include Routers
app.include_router(auth.router)
app.include_router(admin.router)
app.include_router(patients.router)
app.include_router(records.router)
app.include_router(practitioners.router)
app.include_router(analysis.router)
app.include_router(sync.router)
app.include_router(files.router)
app.include_router(prescription.router)
app.include_router(permissions.router)
app.include_router(system.router)

# Mount static files from React build
# Note: Ensure 'npm run build' has been executed in web/frontend
frontend_dist = os.path.join(os.path.dirname(os.path.abspath(__file__)), "frontend", "dist")
if os.path.exists(frontend_dist):
    app.mount("/assets", StaticFiles(directory=os.path.join(frontend_dist, "assets")), name="assets")


def _frontend_file_response(filename: str):
    file_path = os.path.join(frontend_dist, filename)
    if os.path.exists(file_path):
        return FileResponse(file_path)
    return HTMLResponse(content="Not Found", status_code=404)

uploads_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "uploads")
os.makedirs(uploads_dir, exist_ok=True)
app.mount("/uploads", StaticFiles(directory=uploads_dir), name="uploads")

@app.get("/", response_class=HTMLResponse)
async def read_root():
    # Serve the React app
    index_path = os.path.join(frontend_dist, "index.html")
    if os.path.exists(index_path):
        return FileResponse(index_path)
    return HTMLResponse(content="<h1>Frontend build not found. Please run 'npm run build' in web/frontend</h1>", status_code=404)


@app.get("/logo.png")
async def get_logo():
    return _frontend_file_response("logo.png")


@app.get("/favicon.png")
async def get_favicon():
    return _frontend_file_response("favicon.png")


@app.get("/vite.svg")
async def get_vite_logo():
    return _frontend_file_response("vite.svg")

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)

# Build: 7bdcc4cb0774c44bf2d92edbcb3234aa
