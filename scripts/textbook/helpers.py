"""Конструкторы шагов в формате natural_course.json (см. NaturalCourseParser.kt)."""

_ctx = {"lesson": None, "n": 0, "stories": []}


def VOC(text):
    return "Слова урока: " + text


def _step(type_, emoji, title, ro, ru, note, instr, options=None, story_id=""):
    return {"type": type_, "emoji": emoji, "title": title, "ro": ro, "ru": ru, "note": note,
            "instr": instr, "options": options, "story_id": story_id}


def scene(emoji, title, ro, ru, note="", instr="Послушайте фразу, посмотрите перевод и разберите пояснение."):
    return _step("listen_scene", emoji, title, ro, ru, note, instr)


def rec(emoji, title, ro, ru, opts, note="", instr="Послушайте и выберите верный смысл."):
    return _step("recognize", emoji, title, ro, ru, note, instr,
                 [{"label_ru": l, "emoji": e, "is_correct": c} for (l, e, c) in opts])


def gap(emoji, title, ro, ru, choices, note=""):
    # choices[0] — правильный; в JSON перемешиваем детерминированно
    import hashlib
    opts = [{"label_ru": c, "emoji": "", "is_correct": i == 0} for i, c in enumerate(choices)]
    h = int(hashlib.md5(ro.encode()).hexdigest(), 16)
    k = h % len(opts)
    opts = opts[k:] + opts[:k]
    return _step("recognize", emoji, title, ro, ru, note, "Выберите форму, которая подходит вместо пропуска.", opts)


def tpr(emoji, title, ro, ru, opts, note=""):
    return _step("tpr_action", emoji, title, ro, ru, note, "Послушайте просьбу и выберите действие.",
                 [{"label_ru": l, "emoji": e, "is_correct": c} for (l, e, c) in opts])


def rep(emoji, title, ro, ru, note=""):
    return _step("repeat", emoji, title, ro, ru, note,
                 "Послушайте на обычной и медленной скорости, затем произнесите вслух.")


def exp(emoji, title, ro, ru, note=""):
    return _step("phrase_expansion", emoji, title, ro, ru, note,
                 "Проследите, как короткое слово вырастает в полную фразу.")


def story(story_id, title_ro, title_ru, level, emoji, instr_ro, lines, questions):
    return {"type": "_story", "story_id": story_id, "title_ro": title_ro, "title_ru": title_ru, "level": level,
            "emoji": emoji, "lines": lines, "questions": questions}


def proverb(ro, ru, note=""):
    return _step("repeat", "💬", "Пословица урока", ro, ru, note,
                 "Пословица урока: послушайте и повторите, чтобы запомнить.")


def L(num, title, subtitle, level, emoji, steps):
    return {"num": num, "title": title, "subtitle": subtitle, "level": level, "emoji": emoji, "steps": steps}
