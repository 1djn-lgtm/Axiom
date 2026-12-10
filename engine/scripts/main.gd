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

extends Control

const AlexAvatarTexture = preload("res://assets/axiom_avatar_alex.webp")
const RinaAvatarTexture = preload("res://assets/axiom_avatar_rina.webp")
const LearningEngine = preload("res://scripts/learning_engine.gd")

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

    var avatar := TextureButton.new()
    avatar.texture_normal = AlexAvatarTexture
    avatar.texture_pressed = RinaAvatarTexture
    avatar.ignore_texture_size = true
    avatar.stretch_mode = TextureButton.STRETCH_KEEP_ASPECT_COVERED
    avatar.custom_minimum_size = Vector2(46, 46)
    avatar.pressed.connect(func():
        avatar_is_rina = not avatar_is_rina
        avatar.texture_normal = RinaAvatarTexture if avatar_is_rina else AlexAvatarTexture
        status_label.text = "Аватар профиля: Рина." if avatar_is_rina else "Аватар профиля: Алекс."
    )
    top_row.add_child(avatar)

    var profile_copy := VBoxContainer.new()
    profile_copy.add_theme_constant_override("separation", 1)
    top_row.add_child(profile_copy)
    var profile_name := Label.new()
    profile_name.text = "Мой профиль"
    profile_name.add_theme_color_override("font_color", Color.WHITE)
    profile_name.add_theme_font_size_override("font_size", 13)
    profile_copy.add_child(profile_name)
    var profile_role := Label.new()
    profile_role.text = "Ученик"
    profile_role.add_theme_color_override("font_color", MUTED)
    profile_role.add_theme_font_size_override("font_size", 10)
    profile_copy.add_child(profile_role)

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
        var character_tween := create_tween().set_loops()
        character_tween.tween_property(character, "scale", Vector2(1.025, 1.025), 1.35).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)
        character_tween.tween_property(character, "scale", Vector2.ONE, 1.35).set_trans(Tween.TRANS_SINE).set_ease(Tween.EASE_IN_OUT)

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

func _show_section(section: String) -> void:
    match section:
        "home":
            status_label.text = "Главная · продолжай учиться каждый день."
        "lessons":
            _start_lesson("Mathematics")
        "progress":
            status_label.text = "Прогресс · %d XP · %d завершённых уроков." % [xp, completed]
        "awards":
            status_label.text = "Достижения · новые награды появятся по мере занятий."
        "profile":
            status_label.text = "Профиль ученика · локальный режим."
        "settings":
            status_label.text = "Настройки · звук и тема будут добавлены в следующем обновлении."
        "support":
            status_label.text = "Поддержка · напиши нам, если нужна помощь."
        _:
            status_label.text = "Добро пожаловать в Axiom."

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
    title.text = active_subject.to_upper() + "  ·  STARTER QUEST"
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
        _save_progress()
        _refresh_stats()
        status_label.text = "Раунд завершён · %d / %d верно · +%d XP" % [correct_answers, active_questions.size(), correct_answers * 10]
        quest_popup.hide()
        return
    _show_question()

func _refresh_stats() -> void:
    if is_instance_valid(xp_value_label):
        xp_value_label.text = str(xp)
    if is_instance_valid(lessons_value_label):
        lessons_value_label.text = str(completed)
    if is_instance_valid(progress_bar):
        progress_bar.value = min(completed, 10)
    if is_instance_valid(math_review_button):
        var math_count := LearningEngine.pending_count(skill_memory, "Mathematics")
        math_review_button.text = "∑  Повторить математику (%d)" % math_count
        math_review_button.disabled = math_count == 0
    if is_instance_valid(physics_review_button):
        var physics_count := LearningEngine.pending_count(skill_memory, "Physics")
        physics_review_button.text = "⚛  Повторить физику (%d)" % physics_count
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
