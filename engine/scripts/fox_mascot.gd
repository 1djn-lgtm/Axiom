extends Control
class_name AxiomFoxMascot

var elapsed := 0.0
var mood := "happy"

func _ready() -> void:
    custom_minimum_size = Vector2(210, 220)
    pivot_offset = Vector2(105, 110)

func _process(delta: float) -> void:
    elapsed += delta
    scale = Vector2.ONE * (1.0 + sin(elapsed * 2.4) * 0.025)
    rotation = sin(elapsed * 1.7) * 0.025
    queue_redraw()

func _draw() -> void:
    var bob := sin(elapsed * 2.4) * 4.0
    var center := Vector2(105, 112 + bob)
    # Soft character shadow.
    draw_ellipse(Vector2(105, 204), Vector2(65, 10), Color(0.08, 0.16, 0.27, 0.12))
    # Wagging curled tail with a bright cream tip.
    var tail_sway := sin(elapsed * 3.2) * 7.0
    var tail_base := center + Vector2(61, 37)
    draw_line(tail_base, tail_base + Vector2(19, -4 + tail_sway), Color("#B9572D"), 17.0, true)
    draw_circle(tail_base + Vector2(27, -8 + tail_sway), 22, Color("#E87535"))
    draw_circle(tail_base + Vector2(38, -14 + tail_sway), 11, Color("#FFF3DE"))
    # Ears.
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(-62, -44), center + Vector2(-58, -105),
        center + Vector2(-12, -69), center + Vector2(-5, -42)
    ]), Color("#E87535"))
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(5, -43), center + Vector2(25, -70),
        center + Vector2(62, -105), center + Vector2(61, -39)
    ]), Color("#E87535"))
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(-49, -55), center + Vector2(-56, -88),
        center + Vector2(-25, -65)
    ]), Color("#F7B1A0"))
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(24, -65), center + Vector2(55, -88),
        center + Vector2(49, -53)
    ]), Color("#F7B1A0"))
    # Tiny paws and a signature teal explorer scarf.
    draw_ellipse(center + Vector2(-38, 67), Vector2(19, 11), Color("#FFF3DE"))
    draw_ellipse(center + Vector2(38, 67), Vector2(19, 11), Color("#FFF3DE"))
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(-49, 49), center + Vector2(49, 49),
        center + Vector2(39, 65), center + Vector2(-39, 65)
    ]), Color("#2C9D96"))
    draw_colored_polygon(PackedVector2Array([
        center + Vector2(25, 59), center + Vector2(48, 62),
        center + Vector2(44, 88), center + Vector2(31, 77)
    ]), Color("#2C9D96"))
    # Head and face mask.
    draw_circle(center, 76, Color("#E87535"))
    draw_circle(center + Vector2(0, 27), 57, Color("#FFF3DE"))
    draw_circle(center + Vector2(-34, 20), 27, Color("#FFF3DE"))
    draw_circle(center + Vector2(34, 20), 27, Color("#FFF3DE"))
    # Eyes, highlights and nose.
    var blink := 0.12 if fmod(elapsed, 4.3) > 4.12 else 1.0
    draw_line(center + Vector2(-31, -8), center + Vector2(-18, -8 + (1.0 - blink) * 4.0), Color("#27354B"), 5.0, true)
    draw_line(center + Vector2(18, -8), center + Vector2(31, -8 + (1.0 - blink) * 4.0), Color("#27354B"), 5.0, true)
    draw_circle(center + Vector2(-25, -11), 3, Color.WHITE)
    draw_circle(center + Vector2(24, -11), 3, Color.WHITE)
    draw_circle(center + Vector2(0, 20), 7, Color("#27354B"))
    draw_arc(center + Vector2(0, 23), 15, 0.25, PI - 0.25, 18, Color("#A84C3D"), 2.5, true)
    # Cheek blush and tiny star.
    draw_circle(center + Vector2(-49, 25), 8, Color(1.0, 0.48, 0.48, 0.45))
    draw_circle(center + Vector2(49, 25), 8, Color(1.0, 0.48, 0.48, 0.45))
    draw_circle(center + Vector2(80, -66), 5, Color("#FFD166"))
    # Brows, whiskers and an animated orbiting sparkle.
    draw_line(center + Vector2(-33, -20), center + Vector2(-17, -23), Color("#A84C3D"), 3.0, true)
    draw_line(center + Vector2(17, -23), center + Vector2(33, -20), Color("#A84C3D"), 3.0, true)
    draw_line(center + Vector2(-48, 28), center + Vector2(-66, 24), Color("#B96A43"), 2.0, true)
    draw_line(center + Vector2(-48, 36), center + Vector2(-65, 39), Color("#B96A43"), 2.0, true)
    draw_line(center + Vector2(48, 28), center + Vector2(66, 24), Color("#B96A43"), 2.0, true)
    draw_line(center + Vector2(48, 36), center + Vector2(65, 39), Color("#B96A43"), 2.0, true)
    var sparkle := center + Vector2(79, -69) + Vector2(cos(elapsed * 1.7), sin(elapsed * 1.7)) * 5.0
    draw_line(sparkle + Vector2(-7, 0), sparkle + Vector2(7, 0), Color("#FFD166"), 2.0, true)
    draw_line(sparkle + Vector2(0, -7), sparkle + Vector2(0, 7), Color("#FFD166"), 2.0, true)
    draw_circle(sparkle, 3, Color("#FFF3DE"))

func draw_ellipse(at: Vector2, radius: Vector2, color: Color) -> void:
    var points := PackedVector2Array()
    for i in range(32):
        var angle := TAU * float(i) / 32.0
        points.append(at + Vector2(cos(angle) * radius.x, sin(angle) * radius.y))
    draw_colored_polygon(points, color)
