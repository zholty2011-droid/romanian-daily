"""Собирает app/src/main/assets/textbook_course.json из textbook_a.py и textbook_b.py."""
import hashlib, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import textbook_a, textbook_b

OUT = sys.argv[1] if len(sys.argv) > 1 else "textbook_course.json"


def rot(items, key):
    k = int(hashlib.md5(key.encode()).hexdigest(), 16) % len(items)
    return items[k:] + items[:k]


lessons, stories = [], []
for les in textbook_a.LESSONS + textbook_b.LESSONS:
    lid = f"LECTIA_{les['num']:02d}"
    steps = []
    for i, s in enumerate(les["steps"], 1):
        sid = f"{lid}_{i:02d}"
        if s["type"] == "_story":
            q = []
            for j, (qru, opts, ci, expl) in enumerate(s["questions"], 1):
                tagged = [(o, n == ci) for n, o in enumerate(opts)]
                tagged = rot(tagged, f"{sid}_{j}")
                q.append({"id": f"{s['story_id']}_q{j}", "question_ru": qru, "options": [o for o, _ in tagged],
                          "correct_index": [c for _, c in tagged].index(True), "explanation_ru": expl})
            stories.append({"story_id": s["story_id"], "title_ro": s["title_ro"], "title_ru": s["title_ru"],
                            "level": s["level"], "cover_emoji": s["emoji"],
                            "lines": [{"ro": ro, "ru": ru, "emoji": e} for ro, ru, e in s["lines"]],
                            "questions": q})
            steps.append({"step_id": sid, "type": "story",
                          "instruction_ru": "Текст урока (TEXT-SINTEZĂ): прослушайте целиком, разберите по строкам и ответьте на вопросы.",
                          "scene_emoji": s["emoji"], "scene_title_ru": f"Текст: {s['title_ru']}",
                          "romanian_text": s["lines"][0][0], "translation_ru": s["lines"][0][1],
                          "story_id": s["story_id"]})
            continue
        st = {"step_id": sid, "type": s["type"], "instruction_ru": s["instr"], "scene_emoji": s["emoji"],
              "scene_title_ru": s["title"], "romanian_text": s["ro"], "translation_ru": s["ru"]}
        if s["note"]:
            st["grammar_note_ru"] = s["note"]
        if s["options"]:
            opts = s["options"] if s["type"] == "recognize" and "___" in s["ro"] else rot(s["options"], sid)
            st["options"] = [{"id": f"opt_{n}", **o} for n, o in enumerate(opts, 1)]
        steps.append(st)
    lessons.append({"lesson_id": lid, "title": f"Lecția {les['num']}. {les['title']}",
                    "subtitle_ru": f"Учебник, урок {les['num']}. {les['subtitle']}",
                    "level": les["level"], "topic_id": f"textbook_{les['num']:02d}",
                    "estimated_minutes": 20 + len(steps), "steps": steps})

pack = {"pack_id": "textbook_integrare_sociala_v1", "version": 1,
        "title": "Учебник «Limba – mijloc de integrare socială», уроки 3–16",
        "lessons": lessons, "stories": stories, "phrase_chains": []}

# --- проверки по правилам NaturalCourseParser.kt
errs = []
ids = set()
story_ids = {s["story_id"] for s in stories}
for l in lessons:
    for s in l["steps"]:
        if s["step_id"] in ids: errs.append("dup " + s["step_id"])
        ids.add(s["step_id"])
        if not s["romanian_text"] or not s["translation_ru"]: errs.append("empty " + s["step_id"])
        if s["type"] in ("recognize", "tpr_action") and sum(o["is_correct"] for o in s.get("options", [])) != 1:
            errs.append("correct!=1 " + s["step_id"])
        if s["type"] == "story" and s["story_id"] not in story_ids: errs.append("story ref " + s["step_id"])
for s in stories:
    for q in s["questions"]:
        if not (0 <= q["correct_index"] < len(q["options"])) or len(set(q["options"])) != len(q["options"]):
            errs.append("q " + q["id"])
if errs:
    sys.exit("\n".join(errs))

with open(OUT, "w", encoding="utf-8") as f:
    json.dump(pack, f, ensure_ascii=False, indent=2)
    f.write("\n")
print(f"{len(lessons)} lessons, {sum(len(l['steps']) for l in lessons)} steps, {len(stories)} stories -> {OUT}")
