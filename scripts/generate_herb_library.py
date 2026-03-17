import itertools
import json
from pathlib import Path

import pyreadr
from pypinyin import Style, lazy_pinyin, pinyin


HERB_RDA = Path("/tmp/herb_pm.rda")
OUTPUT_JSON = Path("/Users/huangm5/Desktop/mook/chinesemed/android_app/app/src/main/assets/herb_standard_library.json")


ALIAS_MAP = {
    "甘草": ["炙甘草", "生甘草"],
    "半夏": ["姜半夏", "法半夏", "清半夏", "制半夏"],
    "附子": ["制附子", "炮附子", "黑顺片", "白附片"],
    "大黄": ["生大黄", "酒大黄", "熟大黄", "制大黄"],
    "黄芩": ["酒黄芩", "姜黄芩", "子芩", "枯芩"],
    "黄连": ["酒黄连", "姜黄连", "萸黄连"],
    "白术": ["炒白术", "生白术", "麸炒白术"],
    "白芍": ["炒白芍", "酒白芍", "杭白芍"],
    "白芷": ["香白芷"],
    "当归": ["全当归", "当归身", "当归尾", "酒当归"],
    "川芎": ["酒川芎"],
    "地黄": ["生地黄", "熟地黄", "鲜地黄"],
    "山药": ["淮山药", "炒山药", "黄山药"],
    "延胡索": ["醋延胡索", "元胡", "醋元胡"],
    "柴胡": ["北柴胡", "醋柴胡"],
    "香附": ["醋香附", "制香附"],
    "杜仲": ["盐杜仲", "炒杜仲"],
    "续断": ["盐续断"],
    "补骨脂": ["盐补骨脂"],
    "知母": ["盐知母"],
    "泽泻": ["盐泽泻"],
    "黄柏": ["盐黄柏", "酒黄柏"],
    "巴戟天": ["盐巴戟天"],
    "小茴香": ["盐小茴香", "炒小茴香"],
    "益智仁": ["盐益智仁"],
    "车前子": ["盐车前子", "炒车前子"],
    "吴茱萸": ["制吴茱萸"],
    "常山": ["酒常山"],
    "牛膝": ["怀牛膝", "酒牛膝"],
    "丹参": ["酒丹参"],
    "川楝子": ["炒川楝子"],
    "白芥子": ["炒白芥子"],
    "莱菔子": ["炒莱菔子"],
    "王不留行": ["炒王不留行"],
    "牵牛子": ["炒牵牛子"],
    "苍耳子": ["炒苍耳子"],
    "谷芽": ["炒谷芽", "焦谷芽"],
    "麦芽": ["炒麦芽", "焦麦芽"],
    "山楂": ["炒山楂", "焦山楂"],
    "槟榔": ["炒槟榔", "焦槟榔"],
    "鸡内金": ["炒鸡内金", "焦鸡内金"],
    "六神曲": ["焦六神曲", "麸炒六神曲"],
    "枳壳": ["麸炒枳壳"],
    "枳实": ["麸炒枳实"],
    "僵蚕": ["麸炒僵蚕"],
    "苍术": ["麸炒苍术"],
    "薏苡仁": ["炒薏苡仁"],
    "芡实": ["炒芡实"],
    "白扁豆": ["炒白扁豆"],
    "酸枣仁": ["炒酸枣仁"],
    "柏子仁": ["炒柏子仁"],
    "栀子": ["炒栀子", "焦栀子", "姜栀子"],
    "蒲黄": ["蒲黄炭"],
    "艾叶": ["艾叶炭"],
    "地榆": ["地榆炭"],
    "侧柏叶": ["侧柏叶炭", "侧柏炭"],
    "荆芥": ["荆芥炭"],
    "槐花": ["炒槐花", "槐花炭"],
    "桃仁": ["炒桃仁"],
    "苦杏仁": ["炒苦杏仁"],
    "火麻仁": ["炒火麻仁"],
    "苏子": ["紫苏子", "炒苏子"],
    "决明子": ["炒决明子"],
    "厚朴": ["姜厚朴", "制厚朴"],
    "竹茹": ["姜竹茹"],
    "草果": ["姜草果"],
    "诃子": ["诃子肉"],
    "肉豆蔻": ["煨肉豆蔻"],
    "白豆蔻": ["豆蔻", "姜白豆蔻"],
    "罂粟壳": ["蜜罂粟壳"],
    "款冬花": ["蜜款冬花"],
    "紫菀": ["蜜紫菀"],
    "百部": ["蜜百部"],
    "枇杷叶": ["蜜枇杷叶"],
    "桑白皮": ["蜜桑白皮"],
    "麻黄": ["炙麻黄", "蜜麻黄", "麻黄绒"],
    "牡蛎": ["煅牡蛎"],
    "龙骨": ["煅龙骨"],
    "石决明": ["煅石决明"],
    "瓦楞子": ["煅瓦楞子"],
    "赭石": ["煅赭石"],
    "自然铜": ["煅自然铜"],
    "炉甘石": ["煅炉甘石"],
    "磁石": ["煅磁石"],
    "珍珠母": ["煅珍珠母"],
    "明矾": ["枯矾"],
    "天南星": ["制天南星", "胆南星", "姜天南星"],
    "天花粉": ["栝楼根"],
    "瓜蒌": ["全瓜蒌", "瓜蒌皮", "瓜蒌仁"],
    "葶苈子": ["炒葶苈子"],
    "郁李仁": ["炒郁李仁"],
    "大蓟": ["鲜大蓟"],
    "小蓟": ["鲜小蓟"],
    "芦根": ["鲜芦根"],
    "白茅根": ["鲜白茅根"],
    "葛根": ["粉葛", "煨葛根"],
    "忍冬藤": ["金银藤"],
    "鸡血藤": ["大血藤"],
    "阿胶": ["驴皮胶"],
    "龟甲": ["醋龟甲"],
    "鳖甲": ["醋鳖甲"],
    "芫花": ["醋芫花"],
    "甘遂": ["醋甘遂"],
    "京大戟": ["醋京大戟"],
    "商陆": ["醋商陆"],
    "乳香": ["制乳香"],
    "没药": ["制没药"],
    "三棱": ["醋三棱"],
    "莪术": ["醋莪术"],
    "五灵脂": ["醋五灵脂"],
    "乌药": ["台乌药"],
    "菟丝子": ["盐菟丝子"],
    "沙苑子": ["盐沙苑子"],
    "杜仲叶": ["炒杜仲叶"],
    "益母草": ["鲜益母草"],
    "薄荷": ["鲜薄荷"],
    "石斛": ["鲜石斛"],
    "石膏": ["煅石膏"],
    "玄参": ["元参"],
    "牛蒡子": ["炒牛蒡子"],
    "菊花": ["杭菊花"],
    "旋覆花": ["包煎旋覆花"],
    "干姜": ["炮姜", "姜炭"],
    "高良姜": ["良姜"],
}


MANUAL_KEYS = {
    "白术": ["bs"],
    "苍术": ["cs"],
    "炙甘草": ["zgc"],
    "生甘草": ["sgc"],
    "炒白术": ["cbs"],
    "生白术": ["sbs"],
    "麸炒白术": ["fcbs"],
    "姜半夏": ["jbx"],
    "法半夏": ["fbx"],
    "清半夏": ["qbx"],
    "制半夏": ["zbx"],
    "延胡索": ["yhs", "yhsuo"],
    "元胡": ["yh"],
    "醋元胡": ["cyh"],
    "炮姜": ["pj"],
    "姜炭": ["jt"],
    "干姜": ["gj"],
    "生姜": ["sj"],
    "姜黄": ["jh"],
    "高良姜": ["glj", "gl"],
    "良姜": ["lj"],
    "姜黄连": ["jhl"],
    "姜黄芩": ["jhq"],
    "姜竹茹": ["jzr"],
    "姜草果": ["jcg"],
    "姜厚朴": ["jhp"],
    "姜白豆蔻": ["jbdk"],
    "姜天南星": ["jtnx"],
}


def heteronym_initials(text: str) -> list[str]:
    pys = pinyin(text, style=Style.FIRST_LETTER, heteronym=True, strict=False)
    return sorted({"".join(combo).lower() for combo in itertools.product(*pys)})


def build_library():
    result = pyreadr.read_r(str(HERB_RDA))
    df = result["herb_pm"]
    entries = []
    for _, row in df.iterrows():
        name = str(row["Herb_cn_name"]).strip()
        aliases = ALIAS_MAP.get(name, [])
        entries.append(
            {
                "standard_name": name,
                "pinyin": "".join(lazy_pinyin(name, strict=False)).lower(),
                "initials": "".join(lazy_pinyin(name, style=Style.FIRST_LETTER, strict=False)).lower(),
                "alt_initials": sorted(set(heteronym_initials(name) + MANUAL_KEYS.get(name, []))),
                "aliases": aliases,
                "alias_initials": [
                    "".join(lazy_pinyin(alias, style=Style.FIRST_LETTER, strict=False)).lower()
                    for alias in aliases
                ],
                "alias_alt_initials": sorted(
                    {
                        extra
                        for alias in aliases
                        for extra in (heteronym_initials(alias) + MANUAL_KEYS.get(alias, []))
                    }
                ),
            }
        )
    payload = {
        "source": "TCMNP herb_pm (Chinese Pharmacopoeia commonly used herbs) + curated prescription aliases",
        "source_url": "https://db2.ouryao.com/yd2020/index.php?cid=1",
        "standard_count": len(entries),
        "alias_count": sum(len(entry["aliases"]) for entry in entries),
        "search_term_count": len(entries) + sum(len(entry["aliases"]) for entry in entries),
        "entries": entries,
    }
    OUTPUT_JSON.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_JSON.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Wrote {OUTPUT_JSON} with {payload['standard_count']} standards and {payload['alias_count']} aliases")


if __name__ == "__main__":
    build_library()
