from sqlalchemy import create_engine
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker
import os
from dotenv import load_dotenv

# Load environment variables from .env file
load_dotenv()

# --- Connection 1: Primary Database (PostgreSQL) ---
# Use PostgreSQL as the primary database
# Default points to the cloud-hosted PostgreSQL instance.
DATABASE_URL = os.getenv(
    "DATABASE_URL",
    "postgresql://postgres:Chinesemed_2026_DB@8.156.93.189:5432/chinesemed"
)

# Fallback to SQLite if PostgreSQL is not available
if DATABASE_URL.startswith("postgresql"):
    try:
        local_engine = create_engine(
            DATABASE_URL,
            pool_size=5,
            max_overflow=10,
            pool_timeout=30
        )
        print("Using PostgreSQL as primary database")
    except Exception as e:
        print(f"Failed to connect to PostgreSQL: {e}")
        print("Falling back to SQLite")
        DATABASE_URL = "sqlite:///./sql_app.db"
        local_engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
else:
    local_engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})

SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=local_engine)

# --- Connection 2: Cloud Database (PostgreSQL) ---
# Used only by the Sync Service
CLOUD_DATABASE_URL = os.getenv("DATABASE_URL")
cloud_engine = None
SessionCloud = None

if CLOUD_DATABASE_URL and CLOUD_DATABASE_URL.startswith("postgresql"):
    try:
        cloud_engine = create_engine(
            CLOUD_DATABASE_URL, 
            pool_size=5, 
            max_overflow=10,
            pool_timeout=30
        )
        SessionCloud = sessionmaker(autocommit=False, autoflush=False, bind=cloud_engine)
        print("Cloud database engine configured.")
    except Exception as e:
        print(f"Warning: Failed to configure cloud database engine: {e}")

# Base class for models
Base = declarative_base()

# Default Dependency: Returns LOCAL DB session
# The app primarily interacts with this to ensure offline-first capability
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

# Dependency for Sync Service: Returns CLOUD DB session
def get_cloud_db():
    if not SessionCloud:
        print("Error: Cloud session not configured. Check DATABASE_URL.")
        yield None
        return
        
    db = SessionCloud()
    try:
        yield db
    finally:
        db.close()
    
# Export engine as default (for legacy code compatibility if any)
engine = local_engine
