extends Control

const AlexAvatarTexture = preload("res://assets/axiom_avatar_alex.webp")
const RinaAvatarTexture = preload("res://assets/axiom_avatar_rina.webp")
const LearningEngine = preload("res://scripts/learning_engine.gd")
const FirebaseClient = preload("res://scripts/firebase_client.gd")

const NAVY := Color("#17102F")
const PURPLE := Color("#8C4BFF")
const PURPLE_LIGHT := Color("#C7A7FF")
const CANVAS := Color("#0C0918")
const SURFACE := Color("#1A1230")
const SURFACE_SOFT := Color("#24183D")
const MUTED := Color("#B7A9CE")
const CYAN := Color("#6ACDF6")
const GOLD := Color("#FFC56C")

var status_label: Label
var xp_value_label: Label
var lessons_value_label: Label
var progress_bar: ProgressBar
var progress_value_label: Label
var hero_xp_label: Label
var hero_streak_label: Label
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
var avatar_is_rina := false
var profile_name := ""
var streak := 0
var last_study_day := ""
var language_code := "RU"
var animations_enabled := true
var cloud_client: Node
var profile_avatar_button: TextureButton
var profile_name_label: Label
var education_summary_label: Label
var hero_character_nodes: Array[Control] = []
var hero_character_tweens: Array[Tween] = []
var education_country := "RU"
var institution_type := "SCHOOL"
var institution_name := ""
var class_level := 7
var study_program := "GENERAL"
var study_language := "RU"
var exam_goal := "NONE"
var active_homework := false

func _ready() -> void:
    cloud_client = FirebaseClient.new()
    add_child(cloud_client)
    _load_progress()
    _build_ui()
    _refresh_stats()
    _refresh_profile_header()

func _build_ui() -> void:
    set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)

    var background := ColorRect.new()
    background.color = CANVAS
    background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    add_child(background)

    var shell := HBoxContainer.new()
    shell.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
    shell.add_theme_constant_override("separation", 0)
    add_child(shell)

    var sidebar := PanelContainer.new()
    sidebar.custom_minimum_size = Vector2(236, 0)
    sidebar.size_flags_vertical = Control.SIZE_EXPAND_FILL
    sidebar.add_theme_stylebox_override("panel", _panel_style(Color("#100B20"), 0))
    shell.add_child(sidebar)

    var side_margin := MarginContainer.new()
    side_margin.add_theme_constant_override("margin_left", 18)
    side_margin.add_theme_constant_override("margin_right", 18)
    side_margin.add_theme_constant_override("margin_top", 22)
    side_margin.add_theme_constant_override("margin_bottom", 20)
    sidebar.add_child(side_margin)

    var side_column := VBoxContainer.new()
    side_column.add_theme_constant_override("separation", 13)
    side_margin.add_child(side_column)

    var brand_row := HBoxContainer.new()
    brand_row.add_theme_constant_override("separation", 11)
    side_column.add_child(brand_row)

    var logo := PanelContainer.new()
    logo.custom_minimum_size = Vector2(48, 48)
    logo.add_theme_stylebox_override("panel", _panel_style(PURPLE, 15))
    brand_row.add_child(logo)
    var logo_label := Label.new()
    logo_label.text = "A"
    logo_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    logo_label.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
    logo_label.add_theme_color_override("font_color", Color.WHITE)
    logo_label.add_theme_font_size_override("font_size", 28)
    logo.add_child(logo_label)

    var brand_copy := VBoxContainer.new()
    brand_copy.add_theme_constant_override("separation", 1)
    brand_copy.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    brand_row.add_child(brand_copy)
    var brand_name := Label.new()
    brand_name.text = "Axiom"
    brand_name.add_theme_color_override("font_color", Color.WHITE)
    brand_name.add_theme_font_size_override("font_size", 24)
    brand_copy.add_child(brand_name)
    var brand_subtitle := Label.new()
    brand_subtitle.text = "Репетитор нового поколения"
    brand_subtitle.add_theme_color_override("font_color", MUTED)
    brand_subtitle.add_theme_font_size_override("font_size", 10)
    brand_copy.add_child(brand_subtitle)

    var nav_caption := Label.new()
    nav_caption.text = "ОБУЧЕНИЕ"
    nav_caption.add_theme_color_override("font_color", Color("#8B78A8"))
    nav_caption.add_theme_font_size_override("font_size", 10)
    side_column.add_child(nav_caption)

    side_column.add_child(_nav_button("⌂   Главная", "home", true))
    side_column.add_child(_nav_button("▣   Мои занятия", "lessons"))
    side_column.add_child(_nav_button("↗   Прогресс", "progress"))
    side_column.add_child(_nav_button("♜   Достижения", "awards"))

    var account_caption := Label.new()
    account_caption.text = "АККАУНТ"
    account_caption.add_theme_color_override("font_color", Color("#8B78A8"))
    account_caption.add_theme_font_size_override("font_size", 10)
    side_column.add_child(account_caption)
    side_column.add_child(_nav_button("◉   Профиль", "profile"))
    side_column.add_child(_nav_button("▤   Учебное заведение", "education"))
    side_column.add_child(_nav_button("⚙   Настройки", "settings"))
    side_column.add_child(_nav_button("?   Поддержка", "support"))

    var spacer := Control.new()
    spacer.size_flags_vertical = Control.SIZE_EXPAND_FILL
    side_column.add_child(spacer)

    var pro_panel := PanelContainer.new()
    pro_panel.add_theme_stylebox_override("panel", _panel_style(Color("#251638"), 18))
    side_column.add_child(pro_panel)
    var pro_copy := VBoxContainer.new()
    pro_copy.add_theme_constant_override("separation", 6)
    pro_panel.add_child(pro_copy)
    var pro_title := Label.new()
    pro_title.text = "♛  Axiom Pro"
    pro_title.add_theme_color_override("font_color", GOLD)
    pro_title.add_theme_font_size_override("font_size", 17)
    pro_copy.add_child(pro_title)
    var pro_description := Label.new()
    pro_description.text = "Больше возможностей для твоего обучения."
    pro_description.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    pro_description.add_theme_color_override("font_color", Color("#D7CBE9"))
    pro_description.add_theme_font_size_override("font_size", 11)
    pro_copy.add_child(pro_description)
    var pro_button := _action_button("Узнать больше", PURPLE)
    pro_button.pressed.connect(func(): status_label.text = "Axiom Pro · скоро появится больше возможностей.")
    pro_copy.add_child(pro_button)

    var main_area := VBoxContainer.new()
    main_area.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    main_area.size_flags_vertical = Control.SIZE_EXPAND_FILL
    main_area.add_theme_constant_override("separation", 0)
    shell.add_child(main_area)

    var topbar := HBoxContainer.new()
    topbar.custom_minimum_size = Vector2(0, 76)
    topbar.add_theme_constant_override("separation", 14)
    topbar.add_theme_stylebox_override("panel", _panel_style(Color("#120D22"), 0))
    main_area.add_child(topbar)

    var top_margin := MarginContainer.new()
    top_margin.add_theme_constant_override("margin_left", 26)
    top_margin.add_theme_constant_override("margin_right", 28)
    top_margin.add_theme_constant_override("margin_top", 12)
    top_margin.add_theme_constant_override("margin_bottom", 12)
    topbar.add_child(top_margin)

    var top_row := HBoxContainer.new()
    top_row.add_theme_constant_override("separation", 14)
    top_margin.add_child(top_row)

    var search := LineEdit.new()
    search.placeholder_text = "⌕   Поиск по предметам, темам и урокам..."
    search.custom_minimum_size = Vector2(430, 42)
    search.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    search.add_theme_font_size_override("font_size", 13)
    search.add_theme_color_override("font_color", Color.WHITE)
    search.add_theme_color_override("font_placeholder_color", Color("#8E80A7"))
    search.add_theme_stylebox_override("normal", _panel_style(Color("#1A1230"), 14))
    search.add_theme_stylebox_override("focus", _panel_style(Color("#24183D"), 14))
    search.text_submitted.connect(_show_search_results)
    top_row.add_child(search)

    var top_spacer := Control.new()
    top_spacer.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    top_row.add_child(top_spacer)

    var notification := Button.new()
    notification.text = "♧"
    notification.custom_minimum_size = Vector2(42, 42)
    notification.add_theme_font_size_override("font_size", 19)
    notification.add_theme_color_override("font_color", Color.WHITE)
    notification.add_theme_stylebox_override("normal", _panel_style(Color("#211638"), 14))
    notification.pressed.connect(func(): status_label.text = "Уведомлений пока нет.")
    top_row.add_child(notification)

    profile_avatar_button = TextureButton.new()
    profile_avatar_button.ignore_texture_size = true
    profile_avatar_button.stretch_mode = TextureButton.STRETCH_KEEP_ASPECT_COVERED
    profile_avatar_button.custom_minimum_size = Vector2(46, 46)
    profile_avatar_button.pressed.connect(_show_account_popup)
    top_row.add_child(profile_avatar_button)

    var profile_copy := VBoxContainer.new()
    profile_copy.add_theme_constant_override("separation", 1)
    top_row.add_child(profile_copy)
    profile_name_label = Label.new()
    profile_name_label.text = "Мой профиль"
    profile_name_label.add_theme_color_override("font_color", Color.WHITE)
    profile_name_label.add_theme_font_size_override("font_size", 13)
    profile_copy.add_child(profile_name_label)
    education_summary_label = Label.new()
    education_summary_label.text = "Ученик"
    education_summary_label.add_theme_color_override("font_color", MUTED)
    education_summary_label.add_theme_font_size_override("font_size", 10)
    profile_copy.add_child(education_summary_label)

    var scroll := ScrollContainer.new()
    scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
    scroll.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    main_area.add_child(scroll)

    var content_margin := MarginContainer.new()
    content_margin.add_theme_constant_override("margin_left", 26)
    content_margin.add_theme_constant_override("margin_right", 28)
    content_margin.add_theme_constant_override("margin_top", 20)
    content_margin.add_theme_constant_override("margin_bottom", 24)
    scroll.add_child(content_margin)

    var content := VBoxContainer.new()
    content.add_theme_constant_override("separation", 16)
    content_margin.add_child(content)

    var hero_row := HBoxContainer.new()
    hero_row.add_theme_constant_override("separation", 14)
    content.add_child(hero_row)

    var hero := PanelContainer.new()
    hero.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    hero.custom_minimum_size = Vector2(0, 300)
    hero.add_theme_stylebox_override("panel", _panel_style(Color("#24133F"), 26))
    hero_row.add_child(hero)

    var hero_inner := HBoxContainer.new()
    hero_inner.add_theme_constant_override("separation", 8)
    hero.add_child(hero_inner)

    var hero_copy_margin := MarginContainer.new()
    hero_copy_margin.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    hero_copy_margin.add_theme_constant_override("margin_left", 24)
    hero_copy_margin.add_theme_constant_override("margin_right", 8)
    hero_copy_margin.add_theme_constant_override("margin_top", 22)
    hero_copy_margin.add_theme_constant_override("margin_bottom", 22)
    hero_inner.add_child(hero_copy_margin)

    var hero_copy := VBoxContainer.new()
    hero_copy.add_theme_constant_override("separation", 9)
    hero_copy_margin.add_child(hero_copy)

    var hero_eyebrow := Label.new()
    hero_eyebrow.text = "AXIOM  •  ТВОЙ ЛИЧНЫЙ РЕПЕТИТОР"
    hero_eyebrow.add_theme_color_override("font_color", Color("#D5B6FF"))
    hero_eyebrow.add_theme_font_size_override("font_size", 10)
    hero_copy.add_child(hero_eyebrow)

    var headline := Label.new()
    headline.text = "Учись. Развивайся.\nДостигай большего."
    headline.add_theme_color_override("font_color", Color.WHITE)
    headline.add_theme_font_size_override("font_size", 30)
    headline.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    hero_copy.add_child(headline)

    var subtitle := Label.new()
    subtitle.text = "Персональные занятия по математике и физике — от первых шагов до сложных задач."
    subtitle.custom_minimum_size = Vector2(330, 42)
    subtitle.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    subtitle.add_theme_color_override("font_color", Color("#D9CDE9"))
    subtitle.add_theme_font_size_override("font_size", 13)
    hero_copy.add_child(subtitle)

    var hero_actions := HBoxContainer.new()
    hero_actions.add_theme_constant_override("separation", 9)
    hero_copy.add_child(hero_actions)
    var start_button := _action_button("▶  Начать урок", PURPLE)
    start_button.custom_minimum_size = Vector2(165, 48)
    start_button.pressed.connect(func(): _start_lesson("Mathematics"))
    hero_actions.add_child(start_button)
    var progress_button := _action_button("Мой прогресс", Color("#362354"))
    progress_button.pressed.connect(func(): _show_section("progress"))
    hero_actions.add_child(progress_button)

    var hero_metrics := HBoxContainer.new()
    hero_metrics.add_theme_constant_override("separation", 13)
    hero_copy.add_child(hero_metrics)
    hero_xp_label = _popup_label("⚡  %d XP" % xp, GOLD, 12)
    hero_streak_label = _popup_label("🔥  Серия: %d" % streak, GOLD, 12)
    hero_metrics.add_child(hero_xp_label)
    hero_metrics.add_child(hero_streak_label)

    var hero_characters := HBoxContainer.new()
    hero_characters.custom_minimum_size = Vector2(420, 270)
    hero_characters.add_theme_constant_override("separation", -8)
    hero_inner.add_child(hero_characters)

    for character_texture in [AlexAvatarTexture, RinaAvatarTexture]:
        var character := TextureRect.new()
        character.texture = character_texture
        character.custom_minimum_size = Vector2(210, 270)
        character.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
        character.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
        character.clip_contents = true
        hero_characters.add_child(character)
        character.pivot_offset = Vector2(105, 135)
        hero_character_nodes.append(character)

    _start_character_animations()

    var progress_panel := PanelContainer.new()
    progress_panel.custom_minimum_size = Vector2(205, 0)
    progress_panel.add_theme_stylebox_override("panel", _panel_style(Color("#1A1230"), 22))
    hero_row.add_child(progress_panel)

    var progress_copy := VBoxContainer.new()
    progress_copy.add_theme_constant_override("separation", 9)
    progress_panel.add_child(progress_copy)
    var progress_title := Label.new()
    progress_title.text = "ТВОЙ ПРОГРЕСС"
    progress_title.add_theme_color_override("font_color", PURPLE_LIGHT)
    progress_title.add_theme_font_size_override("font_size", 11)
    progress_copy.add_child(progress_title)

    var progress_value := Label.new()
    progress_value.text = str(completed)
    progress_value_label = progress_value
    progress_value.add_theme_color_override("font_color", Color.WHITE)
    progress_value.add_theme_font_size_override("font_size", 38)
    progress_copy.add_child(progress_value)

    var progress_caption := Label.new()
    progress_caption.text = "завершённых уроков"
    progress_caption.add_theme_color_override("font_color", MUTED)
    progress_caption.add_theme_font_size_override("font_size", 11)
    progress_copy.add_child(progress_caption)

    progress_bar = ProgressBar.new()
    progress_bar.custom_minimum_size = Vector2(0, 9)
    progress_bar.max_value = 10
    progress_bar.value = min(completed, 10)
    progress_bar.show_percentage = false
    progress_copy.add_child(progress_bar)

    var quick_row := HBoxContainer.new()
    quick_row.add_theme_constant_override("separation", 10)
    content.add_child(quick_row)
    quick_row.add_child(_quick_card("▣", "Курсы", "Математика и физика", "lessons"))
    quick_row.add_child(_quick_card("ϟ", "Быстрые уроки", "Начни с пяти минут", "lessons"))
    quick_row.add_child(_quick_card("↗", "Аналитика", "Смотри свой прогресс", "progress"))
    quick_row.add_child(_quick_card("♛", "Достижения", "Новые цели и награды", "awards"))
    quick_row.add_child(_quick_card("▤", "Учебный профиль", "Школа • класс • программа", "education"))
    quick_row.add_child(_quick_card("✎", "Домашнее задание", "15 задач по твоему уровню", "homework"))

    var section_row := HBoxContainer.new()
    section_row.add_theme_constant_override("separation", 14)
    content.add_child(section_row)

    var courses_panel := PanelContainer.new()
    courses_panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    courses_panel.add_theme_stylebox_override("panel", _panel_style(SURFACE, 22))
    section_row.add_child(courses_panel)

    var courses_column := VBoxContainer.new()
    courses_column.add_theme_constant_override("separation", 10)
    courses_panel.add_child(courses_column)

    var courses_header := HBoxContainer.new()
    courses_column.add_child(courses_header)
    var courses_title := Label.new()
    courses_title.text = "Мои занятия"
    courses_title.add_theme_color_override("font_color", Color.WHITE)
    courses_title.add_theme_font_size_override("font_size", 20)
    courses_title.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    courses_header.add_child(courses_title)
    var all_courses := Button.new()
    all_courses.text = "Все занятия →"
    all_courses.flat = true
    all_courses.add_theme_color_override("font_color", PURPLE_LIGHT)
    all_courses.pressed.connect(func(): _show_section("lessons"))
    courses_header.add_child(all_courses)

    courses_column.add_child(_course_card("∑", "Математика", "Уравнения, геометрия, функции", "Продолжить", GREEN, "Mathematics"))
    courses_column.add_child(_course_card("⚛", "Физика", "Движение, энергия, электричество", "Начать", CYAN, "Physics"))

    var side_panel := PanelContainer.new()
    side_panel.custom_minimum_size = Vector2(265, 0)
    side_panel.add_theme_stylebox_override("panel", _panel_style(SURFACE, 22))
    section_row.add_child(side_panel)

    var side_copy := VBoxContainer.new()
    side_copy.add_theme_constant_override("separation", 10)
    side_panel.add_child(side_copy)

    var next_title := Label.new()
    next_title.text = "БЛИЖАЙШИЙ ШАГ"
    next_title.add_theme_color_override("font_color", PURPLE_LIGHT)
    next_title.add_theme_font_size_override("font_size", 11)
    side_copy.add_child(next_title)

    var next_heading := Label.new()
    next_heading.text = "Продолжай свой путь"
    next_heading.add_theme_color_override("font_color", Color.WHITE)
    next_heading.add_theme_font_size_override("font_size", 18)
    side_copy.add_child(next_heading)

    var next_description := Label.new()
    next_description.text = "Выбери предмет и выполни короткий раунд. Axiom сохранит результат и подберёт следующие задачи."
    next_description.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    next_description.add_theme_color_override("font_color", MUTED)
    next_description.add_theme_font_size_override("font_size", 12)
    side_copy.add_child(next_description)

    var review_heading := Label.new()
    review_heading.text = "ПОВТОРЕНИЕ ОШИБОК"
    review_heading.add_theme_color_override("font_color", PURPLE_LIGHT)
    review_heading.add_theme_font_size_override("font_size", 11)
    side_copy.add_child(review_heading)

    math_review_button = _action_button("∑  Повторить математику (0)", Color("#32224F"))
    math_review_button.pressed.connect(func(): _start_lesson("Mathematics", true))
    side_copy.add_child(math_review_button)

    physics_review_button = _action_button("⚛  Повторить физику (0)", Color("#1C3048"))
    physics_review_button.pressed.connect(func(): _start_lesson("Physics", true))
    side_copy.add_child(physics_review_button)

    status_label = Label.new()
    status_label.text = "Гостевой режим · прогресс хранится на этом компьютере"
    status_label.add_theme_color_override("font_color", MUTED)
    status_label.add_theme_font_size_override("font_size", 11)
    content.add_child(status_label)

    _animate_in(hero, 0.02)
    _animate_in(progress_panel, 0.08)
    _animate_in(quick_row, 0.14)
    _animate_in(courses_panel, 0.20)
    _animate_in(side_panel, 0.25)

func _stop_character_animations() -> void:
    for tween in hero_character_tweens:
        if is_instance_valid(tween):
            tween.kill()
    hero_character_tweens.clear()
    for character in hero_character_nodes:
        if is_instance_valid(character):
            character.scale = Vector2.ONE

func _start_character_animations() -> void:
    _stop_character_animations()
    if not animations_enabled:
        return
    for character in hero_character_nodes:
        if not is_instance_valid(character):
            continue
        var tween := create_tween().set_loops()
        tween.tween_property(character, "scale", Vector2(1.025, 1.025), 1.35).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)
        tween.tween_property(character, "scale", Vector2.ONE, 1.35).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)
        hero_character_tweens.append(tween)

func _animate_in(control: Control, delay: float = 0.0) -> void:
    if not animations_enabled:
        control.modulate = Color.WHITE
        control.scale = Vector2.ONE
        return
    control.modulate = Color(1.0, 1.0, 1.0, 0.0)
    control.scale = Vector2(0.985, 0.985)
    var tween := create_tween()
    tween.tween_interval(delay)
    tween.set_parallel(true)
    tween.tween_property(control, "modulate", Color.WHITE, 0.28)
    tween.tween_property(control, "scale", Vector2.ONE, 0.36).set_trans(Tween.TRANS_BACK).set_ease(Tween.EASE_OUT)

func _education_summary() -> String:
    if institution_type == "COLLEGE":
        return "Колледж · курс %d" % class_level
    if institution_type == "UNIVERSITY":
        return "Университет · курс %d" % class_level
    var country := "Россия" if education_country == "RU" else ("Румыния" if education_country == "RO" else "International")
    return "%s · класс %d" % [country, class_level]

func _education_bank_level() -> int:
    if institution_type == "COLLEGE":
        return 12
    if institution_type == "UNIVERSITY":
        return 13
    if education_country == "RO" and class_level == 0:
        return 1
    if education_country == "RO" and class_level == 12:
        return 11
    return clampi(class_level, 1, 11)

func _education_profile_payload() -> Dictionary:
    return {
        "educationCountry": education_country,
        "institutionType": institution_type,
        "institutionName": institution_name,
        "classLevel": class_level,
        "studyProgram": study_program,
        "studyLanguage": study_language,
        "examGoal": exam_goal
    }

func _education_goal_options(country: String) -> Array:
    if country == "RU":
        return [
            ["NONE", "Без экзамена"],
            ["SCHOOL", "Школьная программа"],
            ["OGE_EGE", "ОГЭ / ЕГЭ"],
            ["OLYMPIAD", "Олимпиада"],
            ["UNIVERSITY", "Поступление в ВУЗ"]
        ]
    if country == "RO":
        return [
            ["NONE", "Без экзамена"],
            ["SCHOOL", "Школьная программа"],
            ["BAC", "Bacalaureat"],
            ["OLYMPIAD", "Олимпиада"],
            ["UNIVERSITY", "Поступление в ВУЗ"]
        ]
    return [
        ["NONE", "Без экзамена"],
        ["SCHOOL", "Общая программа"],
        ["IB", "IB"],
        ["OLYMPIAD", "Олимпиада"],
        ["UNIVERSITY", "Поступление в ВУЗ"]
    ]

func _populate_education_levels(
    level_picker: OptionButton,
    country: String,
    kind: String,
    selected_level: int
) -> int:
    level_picker.clear()
    var values: Array[int] = []
    if kind == "COLLEGE":
        for value in range(1, 4 if country == "RO" else 5):
            values.append(value)
    elif kind == "UNIVERSITY":
        for value in range(1, 7):
            values.append(value)
    elif kind == "LYCEUM":
        for value in range(5, 13 if country == "RO" else 12):
            values.append(value)
    elif kind == "SCHOOL":
        if country == "RO":
            for value in range(0, 13):
                values.append(value)
        elif country == "RU":
            for value in range(1, 12):
                values.append(value)
        else:
            for value in range(1, 13):
                values.append(value)
    else:
        for value in range(1, 13):
            values.append(value)
    for value in values:
        var label := "Подготовительный класс" if country == "RO" and value == 0 else "Класс %d" % value
        if kind == "COLLEGE" or kind == "UNIVERSITY":
            label = "Курс %d" % value
        level_picker.add_item(label, value)
    var selected_index := level_picker.get_item_index(selected_level)
    if selected_index < 0:
        selected_index = 0
    level_picker.select(selected_index)
    return level_picker.get_selected_id()

func _show_education_popup() -> void:
    var ui := _make_popup("Учебный профиль", 660, 700)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Настрой профиль школы, колледжа, университета или индивидуального обучения. Это влияет на уровень и подбор заданий.", MUTED, 11))

    var country_picker := OptionButton.new()
    country_picker.add_item("Россия", 0)
    country_picker.add_item("Румыния", 1)
    country_picker.add_item("Другая страна / international", 2)
    country_picker.select(0 if education_country == "RU" else (1 if education_country == "RO" else 2))
    box.add_child(_popup_label("Страна / система образования", PURPLE_LIGHT, 10))
    box.add_child(country_picker)

    var type_picker := OptionButton.new()
    var institution_options := [
        ["SCHOOL", "Школа"],
        ["LYCEUM", "Гимназия / лицей"],
        ["COLLEGE", "Колледж / профессиональное"],
        ["UNIVERSITY", "Университет / ВУЗ"],
        ["TUTORING", "Репетиторский центр / курсы"],
        ["HOME", "Домашнее / самостоятельное обучение"]
    ]
    for item in institution_options:
        type_picker.add_item(item[1], type_picker.item_count)
    for index in range(institution_options.size()):
        if institution_options[index][0] == institution_type:
            type_picker.select(index)
    box.add_child(_popup_label("Тип учебного заведения", PURPLE_LIGHT, 10))
    box.add_child(type_picker)

    var level_picker := OptionButton.new()
    box.add_child(_popup_label("Класс / курс", PURPLE_LIGHT, 10))
    box.add_child(level_picker)
    var current_country := education_country
    var current_type := institution_type
    var current_level := _populate_education_levels(level_picker, current_country, current_type, class_level)

    country_picker.item_selected.connect(func(index: int):
        current_country = ["RU", "RO", "INTL"][index]
        current_level = _populate_education_levels(level_picker, current_country, current_type, current_level)
    )
    type_picker.item_selected.connect(func(index: int):
        current_type = institution_options[index][0]
        current_level = _populate_education_levels(level_picker, current_country, current_type, 1)
    )
    level_picker.item_selected.connect(func(index: int):
        current_level = level_picker.get_item_id(index)
    )

    box.add_child(_popup_label("Название учебного заведения (необязательно)", PURPLE_LIGHT, 10))
    var name_input := LineEdit.new()
    name_input.placeholder_text = "Например, школа № 15 или Universitatea..."
    name_input.text = institution_name
    name_input.max_length = 100
    box.add_child(name_input)

    box.add_child(_popup_label("Направление обучения", PURPLE_LIGHT, 10))
    var program_picker := OptionButton.new()
    var programs := [
        ["GENERAL", "Общее"],
        ["SCIENCE", "Естественные науки"],
        ["TECH", "Техническое / IT"],
        ["HUMANITIES", "Гуманитарное"],
        ["ECONOMICS", "Экономика"],
        ["ARTS", "Искусство"],
        ["VOCATIONAL", "Профессиональное"]
    ]
    for item in programs:
        program_picker.add_item(item[1])
    for index in range(programs.size()):
        if programs[index][0] == study_program:
            program_picker.select(index)
    box.add_child(program_picker)

    box.add_child(_popup_label("Язык обучения", PURPLE_LIGHT, 10))
    var language_picker := OptionButton.new()
    var languages := [["RU", "Русский"], ["RO", "Română"], ["EN", "English"], ["OTHER", "Другой"]]
    for item in languages:
        language_picker.add_item(item[1])
    for index in range(languages.size()):
        if languages[index][0] == study_language:
            language_picker.select(index)
    box.add_child(language_picker)

    box.add_child(_popup_label("Учебная цель", PURPLE_LIGHT, 10))
    var goal_picker := OptionButton.new()
    var current_goals: Array = _education_goal_options(current_country)
    for item in current_goals:
        goal_picker.add_item(item[1])
    var initial_goal_index := 0
    for index in range(current_goals.size()):
        if current_goals[index][0] == exam_goal:
            initial_goal_index = index
    goal_picker.select(initial_goal_index)
    country_picker.item_selected.connect(func(_index: int):
        current_goals = _education_goal_options(current_country)
        goal_picker.clear()
        for item in current_goals:
            goal_picker.add_item(item[1])
        goal_picker.select(0)
    )
    box.add_child(goal_picker)

    var save_button := _action_button("Сохранить учебный профиль", PURPLE)
    save_button.pressed.connect(func():
        education_country = current_country
        institution_type = current_type
        class_level = current_level
        institution_name = name_input.text.strip_edges().substr(0, 100)
        study_program = programs[program_picker.selected][0]
        study_language = languages[language_picker.selected][0]
        exam_goal = current_goals[goal_picker.selected][0]
        _save_progress()
        if cloud_client.is_authenticated():
            var saved: Dictionary = await _sync_cloud_profile()
            if not saved.ok:
                status_label.text = "Профиль сохранён локально, но облако недоступно."
                return
        status_label.text = "Учебный профиль сохранён · " + _education_summary()
        ui.popup.hide()
    )
    box.add_child(save_button)

func _show_homework_popup() -> void:
    var ui := _make_popup("Домашнее задание", 560, 340)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label(
        "Axiom подготовит 10 практических задач по выбранному уровню и сохранит ошибки для повторения. Сейчас доступны математика и физика.",
        MUTED,
        12
    ))
    var math := _action_button("∑  Домашнее задание по математике", PURPLE)
    math.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Mathematics", false, true)
    )
    box.add_child(math)
    var physics := _action_button("⚛  Домашнее задание по физике", Color("#258DBE"))
    physics.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Physics", false, true)
    )
    box.add_child(physics)

func _show_account_popup() -> void:
    var ui := _make_popup("Аккаунт Axiom", 620, 720)
    var box: VBoxContainer = ui.content
    var configured := cloud_client != null and cloud_client.is_configured()
    var signed_in := cloud_client != null and cloud_client.has_email_account()

    box.add_child(_popup_label(
        "Прогресс синхронизируется с Android через Firebase." if configured else "Гостевой режим работает локально. Для облачных аккаунтов добавь Firebase API key и Project ID в engine/firebase_config.cfg.",
        MUTED,
        11
    ))

    var identity := HBoxContainer.new()
    identity.add_theme_constant_override("separation", 12)
    var avatar := TextureRect.new()
    avatar.texture = RinaAvatarTexture if avatar_is_rina else AlexAvatarTexture
    avatar.custom_minimum_size = Vector2(68, 68)
    avatar.expand_mode = TextureRect.EXPAND_IGNORE_SIZE
    avatar.stretch_mode = TextureRect.STRETCH_KEEP_ASPECT_COVERED
    identity.add_child(avatar)
    var identity_copy := VBoxContainer.new()
    identity_copy.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    identity_copy.add_child(_popup_label(
        str(cloud_client.user_email) if signed_in else "Гостевой профиль",
        Color.WHITE,
        14
    ))
    identity_copy.add_child(_popup_label(
        "Почта подтверждена" if signed_in and cloud_client.email_verified else ("Проверь почту для подтверждения." if signed_in else "Создай аккаунт или войди, чтобы загрузить прогресс."),
        MUTED,
        10
    ))
    identity.add_child(identity_copy)
    box.add_child(identity)

    var profile_caption := _popup_label("Имя профиля", PURPLE_LIGHT, 10)
    box.add_child(profile_caption)
    var name_input := LineEdit.new()
    name_input.placeholder_text = "Как к тебе обращаться?"
    name_input.text = profile_name
    name_input.max_length = 24
    box.add_child(name_input)

    var avatar_row := HBoxContainer.new()
    avatar_row.add_theme_constant_override("separation", 8)
    var alex_button := _action_button("Алекс", Color("#352052"))
    alex_button.pressed.connect(func():
        avatar_is_rina = false
        avatar.texture = AlexAvatarTexture
        _save_progress()
        if cloud_client.is_authenticated():
            call_deferred("_sync_cloud_profile")
    )
    avatar_row.add_child(alex_button)
    var rina_button := _action_button("Рина", Color("#352052"))
    rina_button.pressed.connect(func():
        avatar_is_rina = true
        avatar.texture = RinaAvatarTexture
        _save_progress()
        if cloud_client.is_authenticated():
            call_deferred("_sync_cloud_profile")
    )
    avatar_row.add_child(rina_button)
    box.add_child(avatar_row)

    var email_input := LineEdit.new()
    email_input.placeholder_text = "Электронная почта"
    email_input.virtual_keyboard_type = LineEdit.KEYBOARD_TYPE_EMAIL_ADDRESS
    if signed_in:
        email_input.text = cloud_client.user_email
        email_input.editable = false
    box.add_child(email_input)

    var password_input := LineEdit.new()
    password_input.placeholder_text = "Пароль (не менее 6 символов)"
    password_input.secret = true
    box.add_child(password_input)

    var message := _popup_label("", Color("#F0D8FF"), 11)
    box.add_child(message)

    var save_profile := _action_button("Сохранить профиль", PURPLE)
    save_profile.pressed.connect(func():
        profile_name = name_input.text.strip_edges().substr(0, 24)
        _save_progress()
        if cloud_client.is_authenticated():
            var saved: Dictionary = await _sync_cloud_profile()
            if not saved.ok:
                message.text = "Локально сохранено; облако: " + str(saved.get("error", "ошибка"))
                return
        message.text = "Профиль сохранён."
    )
    box.add_child(save_profile)

    var sign_in_button := _action_button("Войти", Color("#362354"))
    sign_in_button.disabled = not configured or signed_in
    sign_in_button.pressed.connect(func(): _account_sign_in(email_input.text, password_input.text, message))
    box.add_child(sign_in_button)

    var create_button := _action_button("Создать аккаунт / привязать почту", PURPLE)
    create_button.disabled = not configured or signed_in
    create_button.pressed.connect(func(): _account_create(email_input.text, password_input.text, name_input.text, message))
    box.add_child(create_button)

    var reset_button := _action_button("Забыли пароль? Отправить ссылку", Color("#302047"))
    reset_button.disabled = not configured or signed_in
    reset_button.pressed.connect(func(): _account_reset_password(email_input.text, message))
    box.add_child(reset_button)

    if signed_in and not cloud_client.email_verified:
        var verify_button := _action_button("Отправить письмо подтверждения", Color("#302047"))
        verify_button.pressed.connect(func(): _account_send_verification(message))
        box.add_child(verify_button)

    if signed_in:
        var sync_button := _action_button("Синхронизировать сейчас", Color("#1C3048"))
        sync_button.pressed.connect(func(): _sync_cloud_profile())
        box.add_child(sync_button)
        var sign_out_button := _action_button("Выйти из аккаунта", Color("#3A263A"))
        sign_out_button.pressed.connect(func():
            _account_sign_out(
                message,
                sign_in_button,
                create_button,
                reset_button,
                email_input,
                password_input
            )
        )
        box.add_child(sign_out_button)

        var delete_button := _action_button("Удалить аккаунт", Color("#582834"))
        var delete_confirmation := ConfirmationDialog.new()
        delete_confirmation.title = "Удалить аккаунт Axiom?"
        delete_confirmation.dialog_text = "Будут удалены учётная запись Firebase и облачный профиль. Перед подтверждением введи текущий пароль в поле выше. Локальный гостевой профиль останется на этом компьютере."
        delete_confirmation.confirmed.connect(func(): _account_delete(message, password_input.text))
        add_child(delete_confirmation)
        delete_button.pressed.connect(func(): delete_confirmation.popup_centered())
        box.add_child(delete_button)

    var close_button := _action_button("Готово", Color("#24183D"))
    close_button.pressed.connect(func(): ui.popup.hide())
    box.add_child(close_button)

func _account_sign_in(email: String, password: String, message: Label) -> void:
    message.text = "Входим в аккаунт…"
    var response: Dictionary = await cloud_client.sign_in(email, password)
    if not response.ok:
        message.text = str(response.get("error", "Не удалось войти."))
        return
    var remote: Dictionary = await cloud_client.load_profile()
    if not remote.ok:
        message.text = "Вход выполнен, но облачный профиль пока недоступен: " + str(remote.get("error", ""))
        return
    if bool(remote.get("exists", false)):
        var profile: Dictionary = remote.get("profile", {})
        xp = int(profile.get("xp", 0))
        completed = int(profile.get("lessonsDone", 0))
        streak = int(profile.get("streak", 0))
        language_code = str(profile.get("language", "RU"))
        profile_name = str(profile.get("displayName", ""))
        avatar_is_rina = str(profile.get("avatarId", "alex")) == "rina"
        education_country = str(profile.get("educationCountry", "RU"))
        institution_type = str(profile.get("institutionType", "SCHOOL"))
        institution_name = str(profile.get("institutionName", ""))
        class_level = int(profile.get("classLevel", 7))
        study_program = str(profile.get("studyProgram", "GENERAL"))
        study_language = str(profile.get("studyLanguage", "RU"))
        exam_goal = str(profile.get("examGoal", "NONE"))
        var remote_state: Variant = JSON.parse_string(str(profile.get("desktopSkillState", "{}")))
        skill_memory = remote_state if remote_state is Dictionary else {}
    else:
        xp = 0
        completed = 0
        streak = 0
        last_study_day = ""
        skill_memory = {}
        profile_name = ""
        avatar_is_rina = false
    _save_progress()
    message.text = "Аккаунт подключён. Облачный прогресс загружен."
    _refresh_stats()
    _refresh_profile_header()

func _account_create(email: String, password: String, display_name: String, message: Label) -> void:
    message.text = "Создаём аккаунт…"
    var response: Dictionary = await cloud_client.create_account(email, password)
    if not response.ok:
        message.text = str(response.get("error", "Не удалось создать аккаунт."))
        return
    profile_name = display_name.strip_edges().substr(0, 24)
    _save_progress()
    var verification: Dictionary = await cloud_client.send_verification_email()
    var sync: Dictionary = await cloud_client.sync_profile(
        xp,
        completed,
        streak,
        language_code,
        profile_name,
        "rina" if avatar_is_rina else "alex",
        JSON.stringify(skill_memory),
        _education_profile_payload()
    )
    if not sync.ok:
        message.text = "Аккаунт создан, но синхронизация не завершилась: " + str(sync.get("error", ""))
    elif verification.ok:
        message.text = "Аккаунт создан. Письмо подтверждения отправлено."
    else:
        message.text = "Аккаунт создан. Не удалось отправить письмо подтверждения: " + str(verification.get("error", ""))

func _account_reset_password(email: String, message: Label) -> void:
    message.text = "Отправляем ссылку…"
    var response: Dictionary = await cloud_client.send_password_reset(email)
    message.text = "Ссылка для сброса пароля отправлена." if response.ok else str(response.get("error", "Не удалось отправить ссылку."))

func _account_send_verification(message: Label) -> void:
    message.text = "Отправляем письмо…"
    var response: Dictionary = await cloud_client.send_verification_email()
    message.text = "Письмо подтверждения отправлено." if response.ok else str(response.get("error", "Не удалось отправить письмо."))

func _account_sign_out(
    message: Label,
    sign_in_button: Button,
    create_button: Button,
    reset_button: Button,
    email_input: LineEdit,
    password_input: LineEdit
) -> void:
    message.text = "Сохраняем облачный прогресс перед выходом…"
    var saved: Dictionary = await _sync_cloud_profile()
    if not saved.ok:
        message.text = "Не удалось сохранить прогресс. Выход отменён: " + str(saved.get("error", ""))
        return
    cloud_client.sign_out()
    _load_guest_progress()
    message.text = "Вы вышли. Гостевой профиль снова активен."
    sign_in_button.disabled = false
    create_button.disabled = false
    reset_button.disabled = false
    email_input.editable = true
    email_input.text = ""
    password_input.text = ""

func _account_delete(message: Label, password: String) -> void:
    if password.length() < 6:
        message.text = "Введи текущий пароль, чтобы подтвердить удаление."
        return
    message.text = "Проверяем пароль…"
    var reauth: Dictionary = await cloud_client.reauthenticate(cloud_client.user_email, password)
    if not reauth.ok:
        message.text = str(reauth.get("error", "Не удалось подтвердить пароль."))
        return
    var deleted_uid := cloud_client.user_id
    message.text = "Удаляем аккаунт и облачный профиль…"
    var response: Dictionary = await cloud_client.delete_account()
    if not response.ok:
        message.text = str(response.get("error", "Не удалось удалить аккаунт. Повтори вход и попробуй снова."))
        return
    var cache_path := ProjectSettings.globalize_path("user://axiom_account_" + deleted_uid + ".cfg")
    if FileAccess.file_exists(cache_path):
        DirAccess.remove_absolute(cache_path)
    cloud_client.sign_out()
    _load_guest_progress()
    message.text = "Аккаунт и облачный профиль удалены."

func _nav_button(caption: String, section: String, selected: bool = false) -> Button:
    var button := Button.new()
    button.text = caption
    button.custom_minimum_size = Vector2(0, 43)
    button.alignment = HORIZONTAL_ALIGNMENT_LEFT
    button.add_theme_font_size_override("font_size", 13)
    button.add_theme_color_override("font_color", Color.WHITE if selected else MUTED)
    button.add_theme_stylebox_override("normal", _panel_style(Color("#352052") if selected else Color("#100B20"), 12))
    button.add_theme_stylebox_override("hover", _panel_style(Color("#29183F"), 12))
    button.pressed.connect(func(): _show_section(section))
    return button

func _show_search_results(query: String) -> void:
    var normalized_query := query.strip_edges().to_lower()
    if normalized_query.length() < 2:
        status_label.text = "Для поиска введи хотя бы два символа."
        return

    var matches: Array[Dictionary] = []
    var banks := [
        {"subject": "Mathematics", "tasks": _math_questions()},
        {"subject": "Physics", "tasks": _physics_questions()}
    ]
    for bank in banks:
        var subject := str(bank["subject"])
        var tasks: Array = bank["tasks"]
        for question in tasks:
            var prompt := str(question.get("prompt", ""))
            var skill := str(question.get("skill", ""))
            var subject_name := "математика" if subject == "Mathematics" else "физика"
            if subject_name.contains(normalized_query) or prompt.to_lower().contains(normalized_query) or skill.to_lower().contains(normalized_query):
                matches.append({"subject": subject, "question": question})

    var ui := _make_popup("Результаты поиска", 660, 540)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label(
        "По запросу «%s» найдено: %d" % [query.strip_edges(), matches.size()],
        MUTED,
        12
    ))

    if matches.is_empty():
        box.add_child(_popup_label(
            "Ничего не найдено. Попробуй название темы: например, «проценты», «скорость», «энергия» или «уравнение».",
            Color.WHITE,
            13
        ))
        return

    var scroll := ScrollContainer.new()
    scroll.custom_minimum_size = Vector2(0, 390)
    scroll.size_flags_vertical = Control.SIZE_EXPAND_FILL
    box.add_child(scroll)

    var results_column := VBoxContainer.new()
    results_column.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    results_column.add_theme_constant_override("separation", 9)
    scroll.add_child(results_column)

    for index in range(mini(matches.size(), 12)):
        var item: Dictionary = matches[index]
        var question: Dictionary = item["question"]
        var subject := str(item["subject"])
        var card := PanelContainer.new()
        card.size_flags_horizontal = Control.SIZE_EXPAND_FILL
        card.add_theme_stylebox_override("panel", _panel_style(SURFACE_SOFT, 13))
        results_column.add_child(card)

        var row := HBoxContainer.new()
        row.add_theme_constant_override("separation", 12)
        card.add_child(row)

        var copy := VBoxContainer.new()
        copy.size_flags_horizontal = Control.SIZE_EXPAND_FILL
        copy.add_theme_constant_override("separation", 4)
        row.add_child(copy)
        copy.add_child(_popup_label(
            ("МАТЕМАТИКА" if subject == "Mathematics" else "ФИЗИКА") + " · " + str(question.get("skill", "ТЕМА")),
            PURPLE_LIGHT if subject == "Mathematics" else CYAN,
            10
        ))
        copy.add_child(_popup_label(str(question.get("prompt", "")), Color.WHITE, 12))

        var open_button := _action_button("Открыть", PURPLE)
        open_button.custom_minimum_size = Vector2(104, 42)
        var selected_subject := subject
        var selected_question: Dictionary = question.duplicate(true)
        open_button.pressed.connect(func():
            ui.popup.hide()
            call_deferred("_start_search_task", selected_subject, selected_question)
        )
        row.add_child(open_button)


func _start_search_task(subject: String, question: Dictionary) -> void:
    active_subject = subject
    active_review_only = false
    active_homework = false
    active_questions.clear()
    active_questions.append(question.duplicate(true))
    question_index = 0
    correct_answers = 0
    _build_quest_popup()
    _show_question()
    quest_popup.popup_centered(Vector2i(700, 700))


func _show_section(section: String) -> void:
    match section:
        "home":
            status_label.text = "Главная · продолжай учиться каждый день."
        "lessons":
            _show_lessons_popup()
        "progress":
            _show_progress_popup()
        "awards":
            _show_achievements_popup()
        "profile":
            _show_account_popup()
        "education":
            _show_education_popup()
        "homework":
            _show_homework_popup()
        "settings":
            _show_settings_popup()
        "support":
            _show_support_popup()
        _:
            status_label.text = "Добро пожаловать в Axiom."

func _make_popup(title: String, width: int = 560, height: int = 500) -> Dictionary:
    var popup := PopupPanel.new()
    popup.min_size = Vector2i(width, height)
    popup.transient = true
    popup.close_requested.connect(func(): popup.hide())
    add_child(popup)

    var margin := MarginContainer.new()
    margin.add_theme_constant_override("margin_left", 24)
    margin.add_theme_constant_override("margin_right", 24)
    margin.add_theme_constant_override("margin_top", 22)
    margin.add_theme_constant_override("margin_bottom", 22)
    popup.add_child(margin)

    var column := VBoxContainer.new()
    column.add_theme_constant_override("separation", 11)
    margin.add_child(column)

    var heading := Label.new()
    heading.text = title
    heading.add_theme_color_override("font_color", Color.WHITE)
    heading.add_theme_font_size_override("font_size", 23)
    column.add_child(heading)
    popup.popup_centered()
    _animate_in(column, 0.02)
    return {"popup": popup, "content": column}

func _popup_label(text_value: String, color: Color = MUTED, size: int = 12) -> Label:
    var label := Label.new()
    label.text = text_value
    label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    label.add_theme_color_override("font_color", color)
    label.add_theme_font_size_override("font_size", size)
    return label

func _show_lessons_popup() -> void:
    var ui := _make_popup("Мои занятия", 540, 360)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Выбери предмет, чтобы продолжить обучение.", MUTED, 12))
    var math := _action_button("∑   Математика · начать урок", PURPLE)
    math.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Mathematics")
    )
    box.add_child(math)
    var physics := _action_button("⚛   Физика · начать урок", Color("#258DBE"))
    physics.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Physics")
    )
    box.add_child(physics)
    var math_review := _action_button("↻   Повторить ошибки по математике", Color("#302047"))
    math_review.disabled = LearningEngine.pending_count(skill_memory, "Mathematics") == 0
    math_review.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Mathematics", true)
    )
    box.add_child(math_review)
    var physics_review := _action_button("↻   Повторить ошибки по физике", Color("#1C3048"))
    physics_review.disabled = LearningEngine.pending_count(skill_memory, "Physics") == 0
    physics_review.pressed.connect(func():
        ui.popup.hide()
        _start_lesson("Physics", true)
    )
    box.add_child(physics_review)

func _show_progress_popup() -> void:
    var ui := _make_popup("Твой прогресс", 570, 470)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Локальная статистика и прогресс облачного аккаунта.", MUTED, 12))
    box.add_child(_stat_card("⚡ XP", str(xp)))
    box.add_child(_stat_card("📚 УРОКИ", str(completed)))
    box.add_child(_popup_label("Математика · ошибок к повторению: %d" % LearningEngine.pending_count(skill_memory, "Mathematics"), Color.WHITE, 13))
    box.add_child(_popup_label("Физика · ошибок к повторению: %d" % LearningEngine.pending_count(skill_memory, "Physics"), Color.WHITE, 13))
    box.add_child(_popup_label("Успешные ответы: %d из %d в последнем раунде." % [correct_answers, active_questions.size()], MUTED, 11))

func _show_achievements_popup() -> void:
    var ui := _make_popup("Достижения", 560, 500)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Награды открываются по мере твоего обучения.", MUTED, 12))
    var achievements := [
        ["🌟  Первый шаг", completed >= 1, "Заверши первый урок"],
        ["⚡  Искра знаний", xp >= 20, "Набери 20 XP"],
        ["🏅  Уверенный старт", completed >= 5, "Заверши 5 уроков"],
        ["💎  Сильный результат", xp >= 250, "Набери 250 XP"],
        ["👑  Мастер Axiom", completed >= 25, "Заверши 25 уроков"]
    ]
    for item in achievements:
        var row := HBoxContainer.new()
        row.add_theme_constant_override("separation", 10)
        var icon_label := _popup_label(str(item[0]), GOLD if bool(item[1]) else MUTED, 14)
        icon_label.size_flags_horizontal = Control.SIZE_EXPAND_FILL
        row.add_child(icon_label)
        row.add_child(_popup_label("ОТКРЫТО" if bool(item[1]) else "ЗАКРЫТО", Color("#9BE66F") if bool(item[1]) else MUTED, 10))
        box.add_child(row)
        box.add_child(_popup_label(str(item[2]), MUTED, 10))

func _show_settings_popup() -> void:
    var ui := _make_popup("Настройки", 560, 360)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Визуальные эффекты и поведение приложения.", MUTED, 12))
    var motion := CheckButton.new()
    motion.text = "Плавные анимации персонажей и карточек"
    motion.button_pressed = animations_enabled
    motion.add_theme_color_override("font_color", Color.WHITE)
    motion.toggled.connect(func(enabled: bool):
        animations_enabled = enabled
        if enabled:
            _start_character_animations()
        else:
            _stop_character_animations()
        _save_progress()
        status_label.text = "Анимации включены." if enabled else "Анимации отключены."
    )
    box.add_child(motion)
    box.add_child(_popup_label("Локальный прогресс хранится на этом компьютере. Вход в Axiom связывает его с облачным профилем.", MUTED, 11))

func _show_support_popup() -> void:
    var ui := _make_popup("Поддержка Axiom", 560, 300)
    var box: VBoxContainer = ui.content
    box.add_child(_popup_label("Нашёл ошибку или хочешь предложить улучшение? Открой раздел Issues в репозитории Axiom.", MUTED, 12))
    var issues := _action_button("Открыть поддержку GitHub", PURPLE)
    issues.pressed.connect(func(): OS.shell_open("https://github.com/1djn-lgtm/Axiom/issues"))
    box.add_child(issues)

func _refresh_profile_header() -> void:
    if is_instance_valid(profile_avatar_button):
        profile_avatar_button.texture_normal = RinaAvatarTexture if avatar_is_rina else AlexAvatarTexture
    if is_instance_valid(profile_name_label):
        profile_name_label.text = profile_name if not profile_name.is_empty() else "Мой профиль"
    if is_instance_valid(education_summary_label):
        education_summary_label.text = _education_summary()

func _quick_card(symbol: String, title: String, subtitle: String, section: String) -> Control:
    var panel := PanelContainer.new()
    panel.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    panel.custom_minimum_size = Vector2(0, 86)
    panel.add_theme_stylebox_override("panel", _panel_style(SURFACE, 17))
    var button := Button.new()
    button.text = symbol + "   " + title + "\n" + subtitle
    button.alignment = HORIZONTAL_ALIGNMENT_LEFT
    button.add_theme_font_size_override("font_size", 13)
    button.add_theme_color_override("font_color", Color.WHITE)
    button.add_theme_stylebox_override("normal", _panel_style(SURFACE, 17))
    button.add_theme_stylebox_override("hover", _panel_style(SURFACE_SOFT, 17))
    button.pressed.connect(func(): _show_section(section))
    panel.add_child(button)
    return panel

func _course_card(symbol: String, title: String, description: String, action: String, accent: Color, subject: String) -> Control:
    var panel := PanelContainer.new()
    panel.add_theme_stylebox_override("panel", _panel_style(Color("#211637"), 17))
    var row := HBoxContainer.new()
    row.add_theme_constant_override("separation", 12)
    panel.add_child(row)
    var badge := PanelContainer.new()
    badge.custom_minimum_size = Vector2(58, 58)
    badge.add_theme_stylebox_override("panel", _panel_style(accent.darkened(0.55), 14))
    row.add_child(badge)
    var badge_text := Label.new()
    badge_text.text = symbol
    badge_text.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    badge_text.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
    badge_text.add_theme_color_override("font_color", Color.WHITE)
    badge_text.add_theme_font_size_override("font_size", 24)
    badge.add_child(badge_text)
    var copy := VBoxContainer.new()
    copy.size_flags_horizontal = Control.SIZE_EXPAND_FILL
    copy.add_theme_constant_override("separation", 4)
    row.add_child(copy)
    var title_label := Label.new()
    title_label.text = title
    title_label.add_theme_color_override("font_color", Color.WHITE)
    title_label.add_theme_font_size_override("font_size", 16)
    copy.add_child(title_label)
    var description_label := Label.new()
    description_label.text = description
    description_label.add_theme_color_override("font_color", MUTED)
    description_label.add_theme_font_size_override("font_size", 11)
    copy.add_child(description_label)
    var button := _action_button(action, accent)
    button.custom_minimum_size = Vector2(118, 42)
    button.pressed.connect(func(): _start_lesson(subject))
    row.add_child(button)
    return panel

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

func _start_lesson(subject: String, review_only: bool = false, homework: bool = false) -> void:
    active_subject = subject
    active_review_only = review_only
    active_homework = homework
    var bank := _math_questions() if subject == "Mathematics" else _physics_questions()
    active_questions = LearningEngine.build_session(bank, skill_memory, subject, 10 if homework else 5, review_only)
    if active_questions.is_empty():
        status_label.text = "Пока нет сохранённых заданий для повторения. Сначала пройди урок."
        return
    question_index = 0
    correct_answers = 0
    _build_quest_popup()
    _show_question()
    quest_popup.popup_centered(Vector2i(700, 700))

func _build_quest_popup() -> void:
    if is_instance_valid(quest_popup):
        quest_popup.queue_free()
    quest_popup = PopupPanel.new()
    quest_popup.min_size = Vector2i(620, 640)
    quest_popup.transient = true
    quest_popup.close_requested.connect(func(): quest_popup.hide())
    add_child(quest_popup)

    var margin := MarginContainer.new()
    margin.add_theme_constant_override("margin_left", 28)
    margin.add_theme_constant_override("margin_right", 28)
    margin.add_theme_constant_override("margin_top", 25)
    margin.add_theme_constant_override("margin_bottom", 25)
    quest_popup.add_child(margin)

    var column := VBoxContainer.new()
    column.add_theme_constant_override("separation", 14)
    margin.add_child(column)

    var title := Label.new()
    title.text = ("ДОМАШНЕЕ ЗАДАНИЕ  ·  " if active_homework else "") + active_subject.to_upper()
    title.add_theme_color_override("font_color", PURPLE if active_subject == "Mathematics" else CYAN)
    title.add_theme_font_size_override("font_size", 13)
    column.add_child(title)

    question_label = Label.new()
    question_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    question_label.custom_minimum_size = Vector2(540, 90)
    question_label.add_theme_color_override("font_color", Color.WHITE)
    question_label.add_theme_font_size_override("font_size", 26)
    column.add_child(question_label)

    choices_box = VBoxContainer.new()
    choices_box.add_theme_constant_override("separation", 10)
    column.add_child(choices_box)

    feedback_label = Label.new()
    feedback_label.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART
    feedback_label.custom_minimum_size = Vector2(540, 74)
    feedback_label.add_theme_color_override("font_color", MUTED)
    feedback_label.add_theme_font_size_override("font_size", 15)
    column.add_child(feedback_label)

    next_button = _action_button("Продолжить", PURPLE)
    next_button.visible = false
    next_button.pressed.connect(_next_question)
    column.add_child(next_button)

func _show_question() -> void:
    var question: Dictionary = active_questions[question_index]
    var review_prefix := "↻ ПОВТОРЕНИЕ   ·   " if bool(question.get("is_review", false)) else ""
    question_label.text = review_prefix + "УРОВЕНЬ " + str(question.get("difficulty", 1)) + "/5\n" + str(question["prompt"])
    feedback_label.text = ""
    next_button.visible = false
    for child in choices_box.get_children():
        child.queue_free()
    for i in range(question["choices"].size()):
        var answer_button := _action_button(str(question["choices"][i]), Color("#261A3D"))
        answer_button.add_theme_color_override("font_color", Color.WHITE)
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
        feedback_label.text = "✓ Верно! +10 XP\n" + str(question["explanation"])
        feedback_label.add_theme_color_override("font_color", Color("#A5F07A"))
    else:
        feedback_label.text = "Давай разберём ошибку.\n" + str(question["explanation"])
        feedback_label.add_theme_color_override("font_color", GOLD)
    for child in choices_box.get_children():
        child.disabled = true
    next_button.text = "Завершить раунд" if question_index == active_questions.size() - 1 else "Продолжить"
    next_button.visible = true
    _refresh_stats()

func _next_question() -> void:
    question_index += 1
    if question_index >= active_questions.size():
        completed += 1
        _record_study_day()
        _save_progress()
        _refresh_stats()
        status_label.text = ("Домашнее задание выполнено" if active_homework else "Раунд завершён") + " · %d / %d верно · +%d XP" % [correct_answers, active_questions.size(), correct_answers * 10]
        quest_popup.hide()
        call_deferred("_sync_cloud_profile")
        return
    _show_question()

func _refresh_stats() -> void:
    if is_instance_valid(xp_value_label):
        xp_value_label.text = str(xp)
    if is_instance_valid(lessons_value_label):
        lessons_value_label.text = str(completed)
    if is_instance_valid(progress_bar):
        progress_bar.value = min(completed, 10)
    if is_instance_valid(progress_value_label):
        progress_value_label.text = str(completed)
    if is_instance_valid(hero_xp_label):
        hero_xp_label.text = "⚡  %d XP" % xp
    if is_instance_valid(hero_streak_label):
        hero_streak_label.text = "🔥  Серия: %d" % streak
    if is_instance_valid(math_review_button):
        var math_count := LearningEngine.pending_count(skill_memory, "Mathematics")
        math_review_button.text = "∑  Повторить математику (%d)" % math_count
        math_review_button.disabled = math_count == 0
    if is_instance_valid(physics_review_button):
        var physics_count := LearningEngine.pending_count(skill_memory, "Physics")
        physics_review_button.text = "⚛  Повторить физику (%d)" % physics_count
        physics_review_button.disabled = physics_count == 0

func _progress_path() -> String:
    if cloud_client != null and cloud_client.is_authenticated():
        return "user://axiom_account_" + str(cloud_client.user_id) + ".cfg"
    return "user://axiom_progress.cfg"

func _load_progress() -> void:
    var config := ConfigFile.new()
    if config.load("user://axiom_progress.cfg") == OK:
        xp = int(config.get_value("progress", "xp", 0))
        completed = int(config.get_value("progress", "completed", 0))
        streak = int(config.get_value("progress", "streak", 0))
        last_study_day = str(config.get_value("progress", "last_study_day", ""))
        skill_memory = config.get_value("learning", "skills", {})
        profile_name = str(config.get_value("profile", "display_name", ""))
        avatar_is_rina = str(config.get_value("profile", "avatar_id", "alex")) == "rina"
        animations_enabled = bool(config.get_value("settings", "animations_enabled", true))
        language_code = str(config.get_value("settings", "language", "RU"))
        education_country = str(config.get_value("education", "country", "RU"))
        institution_type = str(config.get_value("education", "type", "SCHOOL"))
        institution_name = str(config.get_value("education", "name", ""))
        class_level = int(config.get_value("education", "level", 7))
        study_program = str(config.get_value("education", "program", "GENERAL"))
        study_language = str(config.get_value("education", "language", "RU"))
        exam_goal = str(config.get_value("education", "goal", "NONE"))

func _load_guest_progress() -> void:
    var config := ConfigFile.new()
    if config.load("user://axiom_progress.cfg") == OK:
        xp = int(config.get_value("progress", "xp", 0))
        completed = int(config.get_value("progress", "completed", 0))
        streak = int(config.get_value("progress", "streak", 0))
        last_study_day = str(config.get_value("progress", "last_study_day", ""))
        skill_memory = config.get_value("learning", "skills", {})
        profile_name = str(config.get_value("profile", "display_name", ""))
        avatar_is_rina = str(config.get_value("profile", "avatar_id", "alex")) == "rina"
        education_country = str(config.get_value("education", "country", "RU"))
        institution_type = str(config.get_value("education", "type", "SCHOOL"))
        institution_name = str(config.get_value("education", "name", ""))
        class_level = int(config.get_value("education", "level", 7))
        study_program = str(config.get_value("education", "program", "GENERAL"))
        study_language = str(config.get_value("education", "language", "RU"))
        exam_goal = str(config.get_value("education", "goal", "NONE"))
    else:
        xp = 0
        completed = 0
        streak = 0
        last_study_day = ""
        skill_memory = {}
        profile_name = ""
        avatar_is_rina = false
        education_country = "RU"
        institution_type = "SCHOOL"
        institution_name = ""
        class_level = 1
        study_program = "GENERAL"
        study_language = "RU"
        exam_goal = "NONE"
    _refresh_stats()
    _refresh_profile_header()

func _midday_timestamp(date_key: String) -> int:
    var parts := date_key.split("-")
    if parts.size() != 3:
        return 0
    var date_value := {
        "year": int(parts[0]),
        "month": int(parts[1]),
        "day": int(parts[2]),
        "hour": 12,
        "minute": 0,
        "second": 0
    }
    return int(Time.get_unix_time_from_datetime_dict(date_value))

func _record_study_day() -> void:
    var today := Time.get_date_string_from_system()
    if last_study_day == today:
        return
    var elapsed := _midday_timestamp(today) - _midday_timestamp(last_study_day)
    if not last_study_day.is_empty() and elapsed == 86400:
        streak += 1
    else:
        streak = 1
    last_study_day = today

func _save_progress() -> void:
    var config := ConfigFile.new()
    config.set_value("progress", "xp", xp)
    config.set_value("progress", "completed", completed)
    config.set_value("progress", "streak", streak)
    config.set_value("progress", "last_study_day", last_study_day)
    config.set_value("learning", "skills", skill_memory)
    config.set_value("profile", "display_name", profile_name)
    config.set_value("profile", "avatar_id", "rina" if avatar_is_rina else "alex")
    config.set_value("settings", "animations_enabled", animations_enabled)
    config.set_value("settings", "language", language_code)
    config.set_value("education", "country", education_country)
    config.set_value("education", "type", institution_type)
    config.set_value("education", "name", institution_name)
    config.set_value("education", "level", class_level)
    config.set_value("education", "program", study_program)
    config.set_value("education", "language", study_language)
    config.set_value("education", "goal", exam_goal)
    config.save(_progress_path())
    _refresh_stats()
    _refresh_profile_header()

func _sync_cloud_profile() -> Dictionary:
    if cloud_client == null or not cloud_client.is_authenticated():
        return {"ok": false, "error": "Нет активного аккаунта."}
    var response: Dictionary = await cloud_client.sync_profile(
        xp,
        completed,
        streak,
        language_code,
        profile_name,
        "rina" if avatar_is_rina else "alex",
        JSON.stringify(skill_memory),
        _education_profile_payload()
    )
    if not response.ok:
        status_label.text = "Облачная синхронизация: " + str(response.get("error", "ошибка"))
    return response

func _format_task_answer(value: float) -> String:
    if absf(value - roundf(value)) < 0.0001:
        return str(roundi(value))
    return str(snappedf(value, 0.01))

func _make_task(
    prompt: String,
    answer: float,
    explanation: String,
    skill: String,
    difficulty: int
) -> Dictionary:
    var correct_text := _format_task_answer(answer)
    var delta := maxf(1.0, absf(answer) * 0.18)
    var candidates: Array[float] = [answer, answer + delta, answer - delta, answer * 2.0 + 1.0]
    var choices: Array[String] = []
    for candidate in candidates:
        var label := _format_task_answer(candidate)
        if not choices.has(label):
            choices.append(label)
    var filler := 1
    while choices.size() < 4:
        choices.append(_format_task_answer(answer + delta * (filler + 1)))
        filler += 1
    choices.shuffle()
    return {
        "prompt": prompt,
        "choices": choices,
        "correct": choices.find(correct_text),
        "explanation": explanation,
        "skill": skill,
        "difficulty": clampi(difficulty, 1, 5)
    }

func _math_questions() -> Array[Dictionary]:
    var level := _education_bank_level()
    var a := maxi(3, level + 2)
    var b := maxi(2, level + 4)
    var c := 2 + level % 5
    var tasks: Array[Dictionary] = []

    if level <= 4:
        tasks = [
            _make_task("Вычисли: %d + %d." % [a, b], a + b, "Сложи числа по разрядам.", "addition", 1),
            _make_task("Вычисли: %d × %d." % [a, c], a * c, "Умножение можно представить как повторное сложение.", "multiplication", 1),
            _make_task("Было %d предметов, %d раздали. Сколько осталось?" % [b * 2, b], b, "Из начального количества вычти то, что раздали.", "subtraction", 1),
            _make_task("Сколько будет половина от %d?" % [c * 2], c, "Половина — это деление на два.", "fractions", 1),
            _make_task("Периметр квадрата со стороной %d см равен…" % [a], a * 4, "Периметр квадрата равен четырём одинаковым сторонам.", "perimeter", 2),
            _make_task("В %d коробках по %d карандашей. Сколько карандашей?" % [c, a], c * a, "Умножь количество коробок на число карандашей в каждой.", "word-problem", 2),
            _make_task("Продолжи ряд: %d, %d, %d, …" % [a, a + 2, a + 4], a + 6, "Каждый следующий член увеличивается на два.", "sequence", 1),
            _make_task("Сколько минут в %d часах?" % [c], c * 60, "В одном часе 60 минут.", "time", 1),
            _make_task("Переведи %d метров в сантиметры." % [c], c * 100, "Один метр содержит сто сантиметров.", "measurement", 2),
            _make_task("Найди площадь прямоугольника %d × %d." % [a, c], a * c, "Площадь прямоугольника равна длине, умноженной на ширину.", "area", 2)
        ]
    elif level <= 9:
        tasks = [
            _make_task("Реши уравнение: x + %d = %d." % [a, a + b], b, "Вычти известное слагаемое из обеих частей.", "equations", 2),
            _make_task("Найди %d процентов от %d." % [25, a * 4], a, "25 процентов — это одна четверть числа.", "percentages", 2),
            _make_task("Найди площадь прямоугольника со сторонами %d и %d." % [a, b], a * b, "Площадь равна произведению сторон.", "area", 2),
            _make_task("Отношение 2 к 3. Сколько будет 2 части, если одна часть равна %d?" % [a], a * 2, "Умножь значение одной части на две.", "ratio", 2),
            _make_task("Тело прошло %d км за %d часа. Найди среднюю скорость." % [a * 2, 2], a, "Скорость равна пути, делённому на время.", "speed", 3),
            _make_task("Два угла треугольника равны %d° и %d°. Найди третий." % [a * 5, b * 4], 180 - a * 5 - b * 4, "Сумма внутренних углов треугольника равна 180°.", "geometry", 3),
            _make_task("Найди среднее чисел %d, %d и %d." % [a, b, c], (a + b + c) / 3.0, "Сложи числа и раздели сумму на три.", "statistics", 2),
            _make_task("Реши: %d x = %d. Найди x." % [c, c * b], b, "Раздели обе части уравнения на коэффициент при x.", "equations", 3),
            _make_task("В мешке %d красных и %d синих шаров. Всего шаров?" % [a, b], a + b, "Сложи количество красных и синих шаров.", "probability", 2),
            _make_task("Катеты прямоугольного треугольника равны 3 и 4. Гипотенуза равна…" , 5, "По теореме Пифагора: 3² + 4² = 25, поэтому гипотенуза равна 5.", "pythagoras", 3)
        ]
    else:
        tasks = [
            _make_task("Для x² − %d x + %d = 0 найди сумму корней." % [a + b, a * b], a + b, "По теореме Виета сумма корней равна коэффициенту при x со знаком минус.", "quadratic", 4),
            _make_task("Найди производную f(x)=x² в точке x=%d." % [a], 2 * a, "Производная x² равна 2x.", "derivative", 4),
            _make_task("Скалярное произведение (1,%d) и (%d,1) равно…" % [a, b], a + b, "Перемножь соответствующие координаты и сложи результаты.", "vectors", 4),
            _make_task("Найди sin 30° в десятичной форме.", 0.5, "sin 30° = 1/2 = 0,5.", "trigonometry", 4),
            _make_task("Сколькими способами можно выбрать 2 элемента из 5?" , 10, "C(5,2)=5×4/2=10.", "combinatorics", 4),
            _make_task("Вычисли log₂(%d)." % [16], 4, "2 в четвёртой степени равно 16.", "logarithms", 5),
            _make_task("Определитель матрицы [[2,1],[1,3]] равен…" , 5, "Определитель равен 2×3 − 1×1 = 5.", "linear-algebra", 5),
            _make_task("Вычисли интеграл от x на отрезке [0;2].", 2, "Первообразная x — x²/2; подстановка границ даёт 2.", "integrals", 5),
            _make_task("Найди предел (x²−%d)/(x−%d) при x→%d." % [a * a, a, a], 2 * a, "Разложи разность квадратов: (x−a)(x+a), предел равен 2a.", "limits", 5),
            _make_task("Реши уравнение: 3x − %d = %d." % [a, b], (a + b) / 3.0, "Прибавь %d к обеим частям и раздели на три." % [a], "algebra", 4)
        ]
    return tasks

func _physics_questions() -> Array[Dictionary]:
    var level := _education_bank_level()
    var mass := maxi(1, level % 8 + 1)
    var speed := maxi(2, level % 7 + 2)
    var time := maxi(2, level % 5 + 2)
    var force := mass * speed
    var tasks: Array[Dictionary] = []

    if level <= 4:
        tasks = [
            _make_task("Тело прошло %d м, а затем ещё %d м. Найди весь путь." % [mass, speed], mass + speed, "Сложи длины двух участков пути.", "distance", 1),
            _make_task("Переведи %d см в миллиметры." % [mass], mass * 10, "В одном сантиметре десять миллиметров.", "measurement", 1),
            _make_task("Сколько секунд в %d минутах?" % [time], time * 60, "В одной минуте 60 секунд.", "time", 1),
            _make_task("Масса предмета %d кг. Сколько это граммов?" % [mass], mass * 1000, "Один килограмм равен тысяче граммов.", "mass", 1),
            _make_task("Температура была %d °C и выросла на %d °C. Найди новую." % [mass, speed], mass + speed, "При повышении температуры прибавь изменение.", "temperature", 1),
            _make_task("Автомобиль прошёл %d м за %d с. Скорость равна…" % [mass * time, time], mass, "Скорость равна расстоянию, делённому на время.", "speed", 2),
            _make_task("Масса %d кг, g=10 Н/кг. Найди вес." % [mass], mass * 10, "Вес равен массе, умноженной на ускорение свободного падения.", "weight", 2),
            _make_task("Сколько метров в %d сантиметрах?" % [speed * 100], speed, "В одном метре сто сантиметров.", "measurement", 1),
            _make_task("Лёгкий предмет массой %d кг и тяжёлый %d кг. Общая масса?" % [mass, speed], mass + speed, "Сложи массы предметов.", "mass", 1),
            _make_task("Путь %d м пройден за %d с. Найди скорость." % [mass * speed, speed], mass, "v=s/t.", "speed", 2)
        ]
    elif level <= 9:
        tasks = [
            _make_task("Масса %d кг, ускорение %d м/с². Найди силу." % [mass, speed], mass * speed, "По второму закону Ньютона F=ma.", "force", 3),
            _make_task("Сила %d Н действует на площадь %d м². Найди давление." % [mass * 10, speed], mass * 10.0 / speed, "Давление равно силе, делённой на площадь.", "pressure", 3),
            _make_task("Масса %d кг, объём %d л. Найди плотность в кг/л." % [mass * speed, speed], mass, "Плотность равна массе, делённой на объём.", "density", 3),
            _make_task("Сила %d Н перемещает тело на %d м. Найди работу." % [mass, speed], mass * speed, "Работа равна силе, умноженной на путь.", "work", 3),
            _make_task("Работа %d Дж выполнена за %d с. Найди мощность." % [mass * speed, speed], mass, "Мощность равна работе, делённой на время.", "power", 3),
            _make_task("Тело массой %d кг подняли на %d м. Найди ΔE при g=10." % [mass, speed], mass * speed * 10, "Потенциальная энергия mgh.", "energy", 3),
            _make_task("Скорость выросла до %d м/с за %d с. Найди ускорение." % [mass * speed, speed], mass, "Ускорение равно изменению скорости, делённому на время.", "acceleration", 3),
            _make_task("Напряжение %d В, ток %d А. Найди сопротивление." % [mass * 12, speed], mass * 12.0 / speed, "По закону Ома R=U/I.", "resistance", 4),
            _make_task("Напряжение %d В и ток %d А. Найди мощность." % [mass, speed], mass * speed, "Электрическая мощность P=UI.", "electricity", 4),
            _make_task("Волна прошла %d м за %d с. Найди скорость." % [mass * time, time], mass, "Скорость волны равна расстоянию, делённому на время.", "waves", 4)
        ]
    else:
        tasks = [
            _make_task("Масса %d кг, ускорение %d м/с². Найди силу." % [mass, speed], force, "Второй закон Ньютона: F=ma.", "newton", 4),
            _make_task("Ток %d А проходит через сопротивление %d Ом. Напряжение равно…" % [mass, speed], mass * speed, "Закон Ома: U=IR.", "electricity", 4),
            _make_task("Тело массой %d кг движется со скоростью %d м/с. Найди кинетическую энергию." % [mass, speed], mass * speed * speed / 2.0, "Кинетическая энергия равна mv²/2.", "mechanics", 5),
            _make_task("Импульс тела массой %d кг и скоростью %d м/с равен…" % [mass, speed], mass * speed, "Импульс p=mv.", "momentum", 4),
            _make_task("Заряд %d Кл движется со скоростью %d м/с в поле 1 Тл. Сила Лоренца равна…" % [mass, speed], mass * speed, "Для перпендикулярного движения F=qvB.", "electromagnetism", 5),
            _make_task("Работа %d Дж выполнена за %d с. Найди мощность." % [mass * speed, speed], mass, "Мощность равна работе, делённой на время.", "power", 4),
            _make_task("Волна движется со скоростью %d м/с и имеет длину %d м. Частота?" % [mass * speed, speed], mass, "Используй f=v/λ.", "waves", 5),
            _make_task("Сопротивления %d Ом и %d Ом соединены последовательно. Общее сопротивление?" % [mass, speed], mass + speed, "При последовательном соединении сопротивления складываются.", "circuits", 4),
            _make_task("Масса %d кг воды нагревается на 1 °C. Удельная теплоёмкость 4200. Сколько кДж примерно?" % [mass], mass * 4.2, "Q=cmΔT; переведи джоули в килоджоули.", "thermodynamics", 5),
            _make_task("Собирающая линза имеет фокусное расстояние 0,1 м. Оптическая сила?" , 10, "D=1/f=10 диоптрий.", "optics", 5)
        ]
    return tasks

func _action_button(caption: String, color: Color) -> Button:
    var button := Button.new()
    button.text = caption
    button.custom_minimum_size = Vector2(0, 48)
    button.add_theme_font_size_override("font_size", 14)
    button.add_theme_color_override("font_color", Color.WHITE if color != Color.WHITE and color != Color("#261A3D") else Color.WHITE)
    var style := _panel_style(color, 14)
    button.add_theme_stylebox_override("normal", style)
    button.add_theme_stylebox_override("hover", _panel_style(color.lightened(0.10), 14))
    button.add_theme_stylebox_override("pressed", _panel_style(color.darkened(0.10), 14))
    button.add_theme_stylebox_override("disabled", _panel_style(Color("#2A203D"), 14))
    return button

func _panel_style(color: Color, radius: int) -> StyleBoxFlat:
    var style := StyleBoxFlat.new()
    style.bg_color = color
    style.border_color = Color("#493568")
    style.set_border_width_all(1)
    style.corner_radius_top_left = radius
    style.corner_radius_top_right = radius
    style.corner_radius_bottom_left = radius
    style.corner_radius_bottom_right = radius
    style.content_margin_left = 18
    style.content_margin_right = 18
    style.content_margin_top = 18
    style.content_margin_bottom = 18
    return style
