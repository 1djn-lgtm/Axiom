extends RefCounted
class_name AxiomLearningEngine

static func _skill(question: Dictionary) -> String:
    return str(question.get("skill", "general"))

static func _skill_key(subject: String, question: Dictionary) -> String:
    return subject + ":" + _skill(question)

static func _question_key(question: Dictionary) -> String:
    return _skill(question) + ":" + str(str(question.get("prompt", "")).hash())

static func pending_count(state: Dictionary, subject: String) -> int:
    var total := 0
    for value in state.values():
        var memory: Dictionary = value
        if str(memory.get("subject", "")) == subject:
            var keys: Array = memory.get("mistake_keys", [])
            total += keys.size()
    return total

static func record_answer(state: Dictionary, subject: String, question: Dictionary, correct: bool) -> void:
    var key := _skill_key(subject, question)
    var old: Dictionary = state.get(key, {})
    var history := str(old.get("history", ""))
    history += "1" if correct else "0"
    history = history.substr(maxi(0, history.length() - 5))

    var correct_count := history.count("1")
    var miss_count := history.count("0")
    var current_difficulty := int(old.get("difficulty", question.get("difficulty", 2)))
    var next_difficulty := current_difficulty
    if history.length() >= 4 and correct_count >= 4:
        next_difficulty = mini(5, current_difficulty + 1)
    elif history.length() >= 4 and miss_count >= 2:
        next_difficulty = maxi(1, current_difficulty - 1)

    var scheduled_keys: Array = old.get("scheduled_keys", []).duplicate()
    var mistake_keys: Array = old.get("mistake_keys", []).duplicate()
    # Migrate previously stored single-card state.
    if scheduled_keys.is_empty() and old.has("question_key"):
        scheduled_keys.append(str(old["question_key"]))
    if mistake_keys.is_empty() and int(old.get("misses", 0)) > 0 and old.has("question_key"):
        mistake_keys.append(str(old["question_key"]))
    var task_key := _question_key(question)
    if not scheduled_keys.has(task_key):
        scheduled_keys.append(task_key)
    while scheduled_keys.size() > 20:
        scheduled_keys.pop_front()
    # Keep separate missed tasks even when they belong to the same topic.
    if not correct:
        if not mistake_keys.has(task_key):
            mistake_keys.append(task_key)
        while mistake_keys.size() > 5:
            mistake_keys.pop_front()
    elif bool(question.get("is_review", false)):
        mistake_keys.erase(task_key)
    var misses := mistake_keys.size()
    var repetitions := int(old.get("repetitions", 0)) + 1 if correct else 0
    var interval_minutes := 24 * 60
    if correct:
        match repetitions:
            1: interval_minutes = 24 * 60
            2: interval_minutes = 3 * 24 * 60
            3: interval_minutes = 7 * 24 * 60
            4: interval_minutes = 14 * 24 * 60
            _: interval_minutes = 30 * 24 * 60
    else:
        interval_minutes = 15 if misses == 1 else (6 * 60 if misses == 2 else 24 * 60)

    state[key] = {
        "subject": subject,
        "skill": _skill(question),
        "difficulty": next_difficulty,
        "history": history,
        "correct_streak": int(old.get("correct_streak", 0)) + 1 if correct else 0,
        "repetitions": repetitions,
        "misses": misses,
        "interval_minutes": interval_minutes,
        "due_at": int(Time.get_unix_time_from_system()) + interval_minutes * 60,
        "question_key": task_key,
        "scheduled_keys": scheduled_keys.duplicate(),
        "mistake_keys": mistake_keys.duplicate()
    }

static func build_session(
    bank: Array[Dictionary],
    state: Dictionary,
    subject: String,
    count: int = 5,
    review_only: bool = false
) -> Array[Dictionary]:
    var result: Array[Dictionary] = []
    var used: Dictionary = {}
    var now := int(Time.get_unix_time_from_system())

    for value in state.values():
        var memory: Dictionary = value
        if str(memory.get("subject", "")) != subject:
            continue
        var eligible := int(memory.get("misses", 0)) > 0 if review_only else int(memory.get("due_at", 0)) <= now
        if not eligible:
            continue
        var task_keys: Array = memory.get("mistake_keys", []) if review_only else memory.get("scheduled_keys", [])
        for wanted_key_value in task_keys:
            var wanted_key := str(wanted_key_value)
            for question in bank:
                if _question_key(question) == wanted_key and not used.has(wanted_key):
                    var review := question.duplicate(true)
                    review["is_review"] = true
                    result.append(review)
                    used[wanted_key] = true
                    break
            if result.size() >= count:
                return result

    if review_only:
        return result

    var fresh := bank.duplicate(true)
    fresh.sort_custom(func(a: Dictionary, b: Dictionary) -> bool:
        var a_key := subject + ":" + _skill(a)
        var b_key := subject + ":" + _skill(b)
        var a_memory: Dictionary = state.get(a_key, {})
        var b_memory: Dictionary = state.get(b_key, {})
        var a_target := int(a_memory.get("difficulty", a.get("difficulty", 2)))
        var b_target := int(b_memory.get("difficulty", b.get("difficulty", 2)))
        return abs(int(a.get("difficulty", 2)) - a_target) < abs(int(b.get("difficulty", 2)) - b_target)
    )

    for question in fresh:
        var fresh_key := _question_key(question)
        if used.has(fresh_key):
            continue
        var item := question.duplicate(true)
        item["is_review"] = false
        result.append(item)
        used[fresh_key] = true
        if result.size() >= count:
            break
    return result
