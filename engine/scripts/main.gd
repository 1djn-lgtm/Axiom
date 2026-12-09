extends Control

const FinnTexture = preload("res://assets/mascot_finn.webp")
const NovaTexture = preload("res://assets/mascot_nova.webp")
const OrbitTexture = preload("res://assets/mascot_orbit.webp")
const LearningEngine = preload("res://scripts/learning_engine.gd")
const NAVY := Color("#172B4D")
const GREEN := Color("#58CC02")
const CANVAS := Color("#F4F7FB")
const MUTED := Color("#77859A")

var status_label: Label
var xp_value_label: Label
var lessons_value_label: Label
var xp := 0
var completed := 0
var active_subject := "Mathematics"
var active_questions: Array[Dictionary] = []
var question_index := 0
var correct_answers := 0
var quest_popup: PopupPanel
var question_label: Label
var choices_box: VBoxContainer
var feedback_label: Label
var next_button: Button
var math_review_button: Button
var physics_review_button: Button
var skill_memory: Dictionary = {}
var active_review_only := false

func _ready() -> void:
    _load_progress()
    _build_ui()
    _refresh_stats()

func _build_ui() -> void:
    set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    var background := ColorRect.new()
    background.color = CANVAS
    background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    add_child(background)

    var margin := MarginContainer.new()
    margin.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    margin.add_theme_constant_override("margin_left", 32)
    margin.add_theme_constant_override("margin_right", 32)
    margin.add_theme_constant_override("margin_top", 36)
    margin.add_theme_constant_override("margin_bottom", 36)
    add_child(margin)

    var column := VBoxContainer.new()
    column.add_theme_constant_override("separation", 18)
    margin.add_child(column)

    var header := HBoxContainer.new()
    column.add_child(header)
    var brand := Label.new()
    brand.text = "AXIOM"
    brand.add_theme_color_override("font_color", NAVY)
    brand.add_theme_font_size_override("font_size", 30)
    brand.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    header.add_child(brand)
    var orbit_icon := TextureRect.new()
    orbit_icon.texture = OrbitTexture
    orbit_icon.custom_minimum_size = Vector2(48, 58)
    orbit_icon.expand_mode = TextureRect.EXPAND_FIT_WIDTH_PROPORTIONAL
    orbit_icon.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_CENTERED
    header.add_child(orbit_icon)
    var language := Label.new()
    language.text = "RU   EN   中文"
    language.add_theme_color_override("font_color", MUTED)
    language.add_theme_font_size_override("font_size", 16)
    header.add_child(language)

    var hero := PanelContainer.new()
    hero.add_theme_stylebox_override("panel", _panel_style(NAVY, 28))
    column.add_child(hero)
    var hero_column := VBoxContainer.new()
    hero_column.add_theme_constant_override("separation", 8)
    hero.add_child(hero_column)

    var eyebrow := Label.new()
    eyebrow.text = "YOUR LEARNING ADVENTURE"
    eyebrow.add_theme_color_override("font_color", Color("#A9E9D8"))
    eyebrow.add_theme_font_size_override("font_size", 12)
    hero_column.add_child(eyebrow)

    var headline := Label.new()
    headline.text = "Small steps.\nBig discoveries."
    headline.add_theme_color_override("font_color", Color.WHITE)
    headline.add_theme_font_size_override("font_size", 32)
    hero_column.add_child(headline)

    var mascot_row := CenterContainer.new()
    hero_column.add_child(mascot_row)
    var fox := TextureRect.new()
    fox.texture = FinnTexture
    fox.custom_minimum_size = Vector2(188, 200)
    fox.expand_mode = TextureRect.EXPAND_FIT_WIDTH_PROPORTIONAL
    fox.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_CENTERED
    fox.pivot_offset = Vector2(94, 100)
    mascot_row.add_child(fox)
    var mascot_tween := create_tween().set_loops()
    mascot_tween.tween_property(fox, "scale", Vector2(1.035, 1.035), 1.25).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)
    mascot_tween.tween_property(fox, "scale", Vector2.ONE, 1.25).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)

    var welcome := Label.new()
    welcome.text = "Meet Finn, your curious fox guide."
    welcome.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    welcome.add_theme_color_override("font_color", Color("#E4F2F4"))
    welcome.add_theme_font_size_override("font_size", 16)
    hero_column.add_child(welcome)

    var stats := HBoxContainer.new()
    stats.add_theme_constant_override("separation", 12)
    column.add_child(stats)
    stats.add_child(_stat_card("⚡ XP", str(xp)))
    stats.add_child(_stat_card("🔥 STREAK", "Guest"))
    stats.add_child(_stat_card("📚 LESSONS", str(completed)))

    var path_title := Label.new()
    path_title.text = "Choose your next discovery"
    path_title.add_theme_color_override("font_color", NAVY)
    path_title.add_theme_font_size_override("font_size", 23)
    column.add_child(path_title)

    var math_button := _action_button("∑   Mathematics  ·  Start a quest", GREEN)
    math_button.pressed.connect(func(): _start_lesson("Mathematics"))
    column.add_child(math_button)

    var physics_button := _action_button("⚛   Physics  ·  Explore the world", Color("#28A9E8"))
    physics_button.pressed.connect(func(): _start_lesson("Physics"))
    column.add_child(physics_button)

    var review_title := Label.new()
    review_title.text = "REVIEW YOUR MISTAKES"
    review_title.add_theme_color_override("font_color", MUTED)
    review_title.add_theme_font_size_override("font_size", 12)
    column.add_child(review_title)

    var review_panel := PanelContainer.new()
    review_panel.add_theme_stylebox_override("panel", _panel_style(Color("#FFF7E9"), 18))
    column.add_child(review_panel)
    var review_row := HBoxContainer.new()
    review_row.add_theme_constant_override("separation", 12)
    review_panel.add_child(review_row)
    var nova := TextureRect.new()
    nova.texture = NovaTexture
    nova.custom_minimum_size = Vector2(74, 90)
    nova.expand_mode = TextureRect.EXPAND_FIT_WIDTH_PROPORTIONAL
    nova.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_CENTERED
    review_row.add_child(nova)
    var review_copy := VBoxContainer.new()
    review_copy.add_theme_constant_override("separation", 4)
    review_row.add_child(review_copy)
    var review_heading := Label.new()
    review_heading.text = "NOVA'S MEMORY LAB"
    review_heading.add_theme_color_override("font_color", NAVY)
    review_heading.add_theme_font_size_override("font_size", 12)
    review_copy.add_child(review_heading)
    var review_description := Label.new()
    review_description.text = "Bring back difficult questions and master them with spaced review."
    review_description.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    review_description.custom_minimum_size = Vector2(250, 42)
    review_description.add_theme_color_override("font_color", MUTED)
    review_description.add_theme_font_size_override("font_size", 11)
    review_copy.add_child(review_description)

    math_review_button = _action_button("∑   Review mathematics (0)", Color("#FFF0D8"))
    math_review_button.pressed.connect(func(): _start_lesson("Mathematics", true))
    column.add_child(math_review_button)

    physics_review_button = _action_button("⚛   Review physics (0)", Color("#E7F4FC"))
    physics_review_button.pressed.connect(func(): _start_lesson("Physics", true))
    column.add_child(physics_review_button)

    status_label = Label.new()
    status_label.text = "Guest mode · progress stays on this device"
    status_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    status_label.add_theme_color_override("font_color", MUTED)
    status_label.add_theme_font_size_override("font_size", 13)
    column.add_child(status_label)

func _stat_card(label: String, value: String) -> Control:
    var panel := PanelContainer.new()
    panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    panel.add_theme_stylebox_override("panel", _panel_style(Color.WHITE, 18))
    var box := VBoxContainer.new()
    box.add_theme_constant_override("separation", 5)
    panel.add_child(box)
    var top := Label.new()
    top.text = label
    top.add_theme_color_override("font_color", MUTED)
    top.add_theme_font_size_override("font_size", 12)
    box.add_child(top)
    var bottom := Label.new()
    bottom.text = value
    bottom.add_theme_color_override("font_color", NAVY)
    bottom.add_theme_font_size_override("font_size", 19)
    box.add_child(bottom)
    if label == "⚡ XP":
        xp_value_label = bottom
    elif label == "📚 LESSONS":
        lessons_value_label = bottom
    return panel

func _start_lesson(subject: String, review_only: bool = false) -> void:
    active_subject = subject
    active_review_only = review_only
    var bank := _math_questions() if subject == "Mathematics" else _physics_questions()
    active_questions = LearningEngine.build_session(bank, skill_memory, subject, 5, review_only)
    if active_questions.is_empty():
        status_label.text = "No saved mistakes yet. Complete a lesson first."
        return
    question_index = 0
    correct_answers = 0
    _build_quest_popup()
    _show_question()
    quest_popup.popup_centered(Vector2i(570, 650))

func _build_quest_popup() -> void:
    if is_instance_valid(quest_popup):
        quest_popup.queue_free()
    quest_popup = PopupPanel.new()
    quest_popup.min_size = Vector2i(520, 600)
    quest_popup.transient = true
    quest_popup.close_requested.connect(func(): quest_popup.hide())
    add_child(quest_popup)

    var margin := MarginContainer.new()
    margin.add_theme_constant_override("margin_left", 24)
    margin.add_theme_constant_override("margin_right", 24)
    margin.add_theme_constant_override("margin_top", 22)
    margin.add_theme_constant_override("margin_bottom", 22)
    quest_popup.add_child(margin)

    var column := VBoxContainer.new()
    column.add_theme_constant_override("separation", 14)
    margin.add_child(column)

    var title := Label.new()
    title.text = active_subject.to_upper() + "  ·  STARTER QUEST"
    title.add_theme_color_override("font_color", GREEN if active_subject == "Mathematics" else Color("#28A9E8"))
    title.add_theme_font_size_override("font_size", 13)
    column.add_child(title)

    question_label = Label.new()
    question_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    question_label.custom_minimum_size = Vector2(450, 90)
    question_label.add_theme_color_override("font_color", NAVY)
    question_label.add_theme_font_size_override("font_size", 25)
    column.add_child(question_label)

    choices_box = VBoxContainer.new()
    choices_box.add_theme_constant_override("separation", 9)
    column.add_child(choices_box)

    feedback_label = Label.new()
    feedback_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    feedback_label.custom_minimum_size = Vector2(450, 70)
    feedback_label.add_theme_color_override("font_color", MUTED)
    feedback_label.add_theme_font_size_override("font_size", 15)
    column.add_child(feedback_label)

    next_button = _action_button("Continue", GREEN)
    next_button.visible = false
    next_button.pressed.connect(_next_question)
    column.add_child(next_button)

func _show_question() -> void:
    var question: Dictionary = active_questions[question_index]
    var review_prefix := "↻ REVIEW   ·   " if bool(question.get("is_review", false)) else ""
    question_label.text = review_prefix + "ADAPTIVE LEVEL " + str(question.get("difficulty", 1)) + "/5\n" + str(question["prompt"])
    feedback_label.text = ""
    next_button.visible = false
    for child in choices_box.get_children():
        child.queue_free()
    for i in range(question["choices"].size()):
        var answer_button := _action_button(str(question["choices"][i]), Color.WHITE)
        answer_button.add_theme_color_override("font_color", NAVY)
        answer_button.pressed.connect(_choose_answer.bind(i))
        choices_box.add_child(answer_button)

func _choose_answer(choice_index: int) -> void:
    var question: Dictionary = active_questions[question_index]
    var correct := choice_index == int(question["correct"])
    LearningEngine.record_answer(skill_memory, active_subject, question, correct)
    _save_progress()
    if correct:
        correct_answers += 1
        xp += 10
        feedback_label.text = "✓ Correct! +10 XP\n" + str(question["explanation"])
        feedback_label.add_theme_color_override("font_color", Color("#3D9F00"))
    else:
        feedback_label.text = "Let's learn from it.\n" + str(question["explanation"])
        feedback_label.add_theme_color_override("font_color", Color("#9A641A"))
    for child in choices_box.get_children():
        child.disabled = true
    next_button.text = "Finish quest" if question_index == active_questions.size() - 1 else "Continue"
    next_button.visible = true
    _refresh_stats()

func _next_question() -> void:
    question_index += 1
    if question_index >= active_questions.size():
        completed += 1
        _save_progress()
        _refresh_stats()
        status_label.text = "Quest complete · %d / %d correct · +%d XP" % [correct_answers, active_questions.size(), correct_answers * 10]
        quest_popup.hide()
        return
    _show_question()

func _refresh_stats() -> void:
    if is_instance_valid(xp_value_label):
        xp_value_label.text = str(xp)
    if is_instance_valid(lessons_value_label):
        lessons_value_label.text = str(completed)
    if is_instance_valid(math_review_button):
        var math_count := LearningEngine.pending_count(skill_memory, "Mathematics")
        math_review_button.text = "∑   Review mathematics (%d)" % math_count
        math_review_button.disabled = math_count == 0
    if is_instance_valid(physics_review_button):
        var physics_count := LearningEngine.pending_count(skill_memory, "Physics")
        physics_review_button.text = "⚛   Review physics (%d)" % physics_count
        physics_review_button.disabled = physics_count == 0

func _load_progress() -> void:
    var config := ConfigFile.new()
    if config.load("user://axiom_progress.cfg") == OK:
        xp = int(config.get_value("progress", "xp", 0))
        completed = int(config.get_value("progress", "completed", 0))
        skill_memory = config.get_value("learning", "skills", {})

func _save_progress() -> void:
    var config := ConfigFile.new()
    config.set_value("progress", "xp", xp)
    config.set_value("progress", "completed", completed)
    config.set_value("learning", "skills", skill_memory)
    config.save("user://axiom_progress.cfg")
    _refresh_stats()

func _math_questions() -> Array[Dictionary]:
    return [
        {"prompt": "What is 7 + 5?", "choices": ["10", "12", "13", "14"], "correct": 1, "explanation": "7 + 5 = 12. Make 10 first, then add 2.", "skill": "arithmetic", "difficulty": 1},
        {"prompt": "Solve: x + 6 = 13.", "choices": ["5", "7", "8", "9"], "correct": 1, "explanation": "Subtract 6 from both sides: x = 7.", "skill": "equations", "difficulty": 2},
        {"prompt": "A rectangle is 4 cm by 3 cm. What is its area?", "choices": ["7 cm²", "12 cm²", "14 cm²", "16 cm²"], "correct": 1, "explanation": "Area = length × width = 4 × 3 = 12 cm².", "skill": "geometry", "difficulty": 2},
        {"prompt": "What is 25% of 80?", "choices": ["10", "15", "20", "25"], "correct": 2, "explanation": "25% is one quarter. 80 ÷ 4 = 20.", "skill": "percentages", "difficulty": 3},
        {"prompt": "Continue the pattern: 2, 4, 6, ...", "choices": ["7", "8", "9", "10"], "correct": 1, "explanation": "The sequence increases by 2, so the next number is 8.", "skill": "sequences", "difficulty": 1}
    ]

func _physics_questions() -> Array[Dictionary]:
    return [
        {"prompt": "A body travels 3 m, then another 4 m. What distance did it travel?", "choices": ["5 m", "6 m", "7 m", "8 m"], "correct": 2, "explanation": "Total distance is the sum of both segments: 3 + 4 = 7 m.", "skill": "measurement", "difficulty": 1},
        {"prompt": "A car travels 20 m in 4 s. What is its speed?", "choices": ["4 m/s", "5 m/s", "6 m/s", "8 m/s"], "correct": 1, "explanation": "Speed = distance ÷ time = 20 ÷ 4 = 5 m/s.", "skill": "kinematics", "difficulty": 2},
        {"prompt": "A 2 kg object accelerates at 3 m/s². What force acts on it?", "choices": ["5 N", "6 N", "8 N", "9 N"], "correct": 1, "explanation": "Newton's second law: F = ma = 2 × 3 = 6 N.", "skill": "dynamics", "difficulty": 3},
        {"prompt": "A 12 V source is connected to a 3 Ω resistor. What current flows?", "choices": ["2 A", "3 A", "4 A", "6 A"], "correct": 2, "explanation": "Ohm's law: I = U/R = 12/3 = 4 A.", "skill": "electricity", "difficulty": 3},
        {"prompt": "The angle of incidence is 35°. What is the angle of reflection?", "choices": ["25°", "35°", "55°", "70°"], "correct": 1, "explanation": "The law of reflection says the angle of reflection equals the angle of incidence.", "skill": "optics", "difficulty": 2}
    ]

func _action_button(caption: String, color: Color) -> Button:
    var button := Button.new()
    button.text = caption
    button.custom_minimum_size = Vector2(0, 54)
    button.add_theme_font_size_override("font_size", 16)
    button.add_theme_color_override("font_color", NAVY)
    var style := _panel_style(color, 16)
    button.add_theme_stylebox_override("normal", style)
    button.add_theme_stylebox_override("hover", style)
    button.add_theme_stylebox_override("pressed", style)
    button.add_theme_stylebox_override("disabled", style)
    return button

func _panel_style(color: Color, radius: int) -> StyleBoxFlat:
    var style := StyleBoxFlat.new()
    style.bg_color = color
    style.corner_radius_top_left = radius
    style.corner_radius_top_right = radius
    style.corner_radius_bottom_left = radius
    style.corner_radius_bottom_right = radius
    style.content_margin_left = 18
    style.content_margin_right = 18
    style.content_margin_top = 18
    style.content_margin_bottom = 18
    return style
