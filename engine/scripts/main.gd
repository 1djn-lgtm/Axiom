extends Control

const FoxMascot = preload("res://scripts/fox_mascot.gd")
const NAVY := Color("#172B4D")
const GREEN := Color("#58CC02")
const CANVAS := Color("#F4F7FB")
const MUTED := Color("#77859A")

var status_label: Label
var xp := 0
var completed := 0

func _ready() -> void:
    _build_ui()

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
    var fox := FoxMascot.new()
    mascot_row.add_child(fox)

    var welcome := Label.new()
    welcome.text = "Meet Finn, your curious fox guide."
    welcome.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    welcome.add_theme_color_override("font_color", Color("#E4F2F4"))
    welcome.add_theme_font_size_override("font_size", 16)
    hero_column.add_child(welcome)

    var stats := HBoxContainer.new()
    stats.add_theme_constant_override("separation", 12)
    column.add_child(stats)
    stats.add_child(_stat_card("⚡ XP", "0"))
    stats.add_child(_stat_card("🔥 STREAK", "0 days"))
    stats.add_child(_stat_card("📚 LESSONS", "0"))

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

    status_label = Label.new()
    status_label.text = "Guest mode · progress stays on this device"
    status_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
    status_label.add_theme_color_override("font_color", MUTED)
    status_label.add_theme_font_size_override("font_size", 13)
    column.add_child(status_label)

func _start_lesson(subject: String) -> void:
    completed += 1
    xp += 10
    status_label.text = "%s quest started · +10 XP · Guest progress" % subject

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
    return panel

func _action_button(caption: String, color: Color) -> Button:
    var button := Button.new()
    button.text = caption
    button.custom_minimum_size = Vector2(0, 62)
    button.add_theme_font_size_override("font_size", 17)
    button.add_theme_color_override("font_color", NAVY)
    var style := _panel_style(color, 18)
    button.add_theme_stylebox_override("normal", style)
    button.add_theme_stylebox_override("hover", style)
    button.add_theme_stylebox_override("pressed", style)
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
