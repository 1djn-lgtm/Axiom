package com.axiom.learn

internal object QuestionBank {
    private val mathKinds = mapOf(
        1 to listOf("add", "subtract", "compare", "double", "sequence"),
        2 to listOf("add", "subtract", "multiply", "divide", "convert"),
        3 to listOf("fraction", "multiply", "divide", "perimeter", "time"),
        4 to listOf("decimal", "multiply", "area", "fraction", "angles"),
        5 to listOf("fraction_add", "percent", "decimal_mult", "volume", "ratio"),
        6 to listOf("negative", "ratio", "proportion", "mean", "area"),
        7 to listOf("linear", "percent", "power", "speed", "triangle"),
        8 to listOf("system", "function", "pythagoras", "probability", "linear"),
        9 to listOf("quadratic", "probability", "similarity", "trig", "sequence"),
        10 to listOf("trig", "derivative", "vector", "log", "progression"),
        11 to listOf("integral", "limit", "derivative", "combinatorics", "probability"),
        12 to listOf("matrix", "complex", "derivative", "integral", "statistics"),
        13 to listOf("linear_algebra", "differential", "series", "multivariable", "probability"),
        14 to listOf("number_theory", "combinatorics", "inequality", "geometry", "functional")
    )
    private val physicsKinds = mapOf(
        1 to listOf("distance", "length_convert", "time", "mass", "temperature"),
        2 to listOf("distance", "length_convert", "time", "mass", "speed"),
        3 to listOf("speed", "distance", "time", "weight", "temperature"),
        4 to listOf("speed", "force", "density", "temperature", "pressure"),
        5 to listOf("force", "pressure", "work", "density", "energy"),
        6 to listOf("speed", "acceleration", "work", "power", "density"),
        7 to listOf("force", "pressure", "work", "power", "density"),
        8 to listOf("heat", "ohm", "voltage", "wave", "reflection"),
        9 to listOf("resistance", "electric_power", "momentum", "lens", "efficiency"),
        10 to listOf("kinematics", "force", "energy", "momentum", "heat"),
        11 to listOf("coulomb", "field", "capacitance", "wave", "photon"),
        12 to listOf("mechanics", "thermodynamics", "electricity", "optics", "oscillation"),
        13 to listOf("electromagnetism", "quantum", "thermodynamics", "mechanics", "waves"),
        14 to listOf("olympiad_mechanics", "electrostatics", "optics", "thermodynamics", "circuits")
    )

    fun build(
        lang: Lang,
        subject: Subject,
        grade: Int,
        curriculumCode: String = "RU",
        curriculumGrade: Int = grade,
        examGoal: String = "NONE",
        institutionType: String = "SCHOOL"
    ): List<Question> {
        val level = grade.coerceIn(1, 14)
        val baseKinds = (if (subject == Subject.MATH) mathKinds else physicsKinds).getValue(level)
        val kinds = baseKinds + if (subject == Subject.MATH) "word_problem" else "experiment"
        return kinds.flatMapIndexed { family, kind ->
            (0 until 10).map { variant ->
                if (subject == Subject.MATH) mathQuestion(lang, level, family, variant, kind, curriculumCode, curriculumGrade, examGoal, institutionType)
                else physicsQuestion(lang, level, family, variant, kind, curriculumCode, curriculumGrade, examGoal, institutionType)
            }
        }
    }

    private fun mathQuestion(lang: Lang, grade: Int, family: Int, variant: Int, kind: String, curriculumCode: String, curriculumGrade: Int, examGoal: String, institutionType: String): Question {
        val a = 2 + (grade * 3 + family * 5 + variant * 2) % 17
        val b = 2 + (grade * 7 + family * 3 + variant * 3) % 13
        val c = 2 + (variant * 3 + family + grade) % 9
        val p = listOf(10, 15, 20, 25, 30, 40, 50)[variant % 7]
        val generated = when (kind) {
            "add" -> Generated(tr(lang, "Сколько будет $a + $b?", "What is $a + $b?", "$a + $b 等于多少？"), a + b, "$a + $b = ${a+b}.", "$a + $b = ${a+b}.", "$a + $b = ${a+b}。")
            "subtract" -> { val x = maxOf(a,b); val y = minOf(a,b); Generated(tr(lang, "Вычисли: $x − $y", "Calculate: $x − $y", "计算：$x − $y"), x-y, "$x − $y = ${x-y}.", "$x − $y = ${x-y}.", "$x − $y = ${x-y}。") }
            "compare" -> Generated(tr(lang, "Какое число больше: $a или $b?", "Which number is greater: $a or $b?", "哪个数更大：$a 还是 $b？"), maxOf(a,b), "Сравни разряды и числовые значения.", "Compare place values and numerical values.", "比较数位和数值。")
            "double" -> Generated(tr(lang, "Найди удвоенное число $a.", "Find double $a.", "求 $a 的两倍。"), a*2, "Удвоить — значит умножить на 2.", "Double means multiply by 2.", "两倍就是乘以 2。")
            "sequence" -> Generated(tr(lang, "Продолжи ряд: $a, ${a+2}, ${a+4}, ...", "Continue the pattern: $a, ${a+2}, ${a+4}, ...", "继续数列：$a，${a+2}，${a+4}，..."), a+6, "Каждый раз прибавляем 2.", "Add 2 each time.", "每次加 2。")
            "multiply" -> Generated(tr(lang, "Вычисли произведение: $a × $b", "Calculate the product: $a × $b", "计算乘积：$a × $b"), a*b, "$a × $b = ${a*b}.", "$a × $b = ${a*b}.", "$a × $b = ${a*b}。")
            "divide" -> { val x = a*b; Generated(tr(lang, "Раздели $x на $a.", "Divide $x by $a.", "$x 除以 $a。"), b, "$x ÷ $a = $b.", "$x ÷ $a = $b.", "$x ÷ $a = $b。") }
            "convert" -> Generated(tr(lang, "Переведи $a метров в сантиметры.", "Convert $a metres to centimetres.", "把 $a 米换算成厘米。"), a*100, "1 м = 100 см.", "1 m = 100 cm.", "1 米 = 100 厘米。")
            "fraction" -> { val n = a % 5 + 1; val d = n*2; Generated(tr(lang, "Чему равна половина от $d частей?", "What is half of $d equal parts?", "$d 等份的一半是多少？"), n, "Половина от $d — это $n.", "Half of $d is $n.", "$d 的一半是 $n。") }
            "perimeter" -> Generated(tr(lang, "Найди периметр прямоугольника со сторонами $a см и $b см.", "Find the perimeter of a rectangle with sides $a cm and $b cm.", "求长为 $a 厘米、宽为 $b 厘米的长方形周长。"), 2*(a+b), "P = 2(a + b) = ${2*(a+b)} см.", "P = 2(a + b) = ${2*(a+b)} cm.", "P = 2(a + b) = ${2*(a+b)} 厘米。")
            "time" -> Generated(tr(lang, "Сколько минут в $a часах?", "How many minutes are in $a hours?", "$a 小时有多少分钟？"), a*60, "В одном часе 60 минут.", "There are 60 minutes in one hour.", "一小时有 60 分钟。")
            "decimal" -> { val x = a.toDouble()/10; val y = b.toDouble()/10; val ans = x+y; Generated(tr(lang, "Вычисли: $x + $y", "Calculate: $x + $y", "计算：$x + $y"), ans, "Сложи десятые и целые разряды отдельно.", "Add tenths and whole-number places carefully.", "分别计算十分位和整数位。") }
            "area" -> Generated(tr(lang, "Площадь прямоугольника со сторонами $a и $b равна…", "The area of a rectangle with sides $a and $b is…", "边长为 $a 和 $b 的长方形面积是……"), a*b, "S = a × b = ${a*b}.", "A = a × b = ${a*b}.", "S = a × b = ${a*b}。")
            "fraction_add" -> { val ans = (a%5+1)+(b%5+1); Generated(tr(lang, "Сложи дроби с одинаковым знаменателем: ${a%5+1}/10 + ${b%5+1}/10. Сколько десятых?", "Add like-denominator fractions: ${a%5+1}/10 + ${b%5+1}/10. How many tenths?", "计算同分母分数：${a%5+1}/10 + ${b%5+1}/10。结果是多少个十分之一？"), ans, "При одинаковых знаменателях складываем числители.", "With equal denominators, add the numerators.", "分母相同时，分子相加。") }
            "percent" -> Generated(tr(lang, "Найди $p% от ${a*10}.", "Find $p% of ${a*10}.", "求 ${a*10} 的 $p%。"), a*10*p/100, "$p% = $p/100; умножь число на эту долю.", "$p% = $p/100; multiply the value by this fraction.", "$p% = $p/100；用这个比例乘以原数。")
            "decimal_mult" -> { val x = a.toDouble()/10; val y = b.toDouble()/10; val ans = x*y; Generated(tr(lang, "Вычисли $x × $y.", "Calculate $x × $y.", "计算 $x × $y。"), ans, "Умножь как целые числа, затем учти два десятичных знака.", "Multiply as whole numbers, then place two decimal digits.", "先按整数相乘，再处理两位小数。") }
            "volume" -> Generated(tr(lang, "Найди объём прямоугольного параллелепипеда $a × $b × $c.", "Find the volume of a cuboid $a × $b × $c.", "求长方体 $a × $b × $c 的体积。"), a*b*c, "V = a × b × c = ${a*b*c}.", "V = a × b × c = ${a*b*c}.", "V = a × b × c = ${a*b*c}。")
            "ratio" -> Generated(tr(lang, "Найди НОД чисел $a и $b.", "Find the greatest common divisor of $a and $b.", "求 $a 和 $b 的最大公因数。"), gcd(a,b), "Найди наибольший общий делитель чисел $a и $b: это ${gcd(a,b)}.", "Find gcd($a, $b) = ${gcd(a,b)}.", "求最大公因数 gcd($a, $b) = ${gcd(a,b)}。")
            "negative" -> Generated(tr(lang, "Вычисли: −$a + $b.", "Calculate: −$a + $b.", "计算：−$a + $b。"), b-a, "Сложение чисел с разными знаками сводится к вычитанию модулей.", "Adding numbers with different signs means subtracting absolute values.", "异号数相加，计算绝对值之差。")
            "proportion" -> Generated(tr(lang, "Если $a предметов стоят ${a* b}, сколько стоят $b предметов?", "If $a items cost ${a*b}, how much do $b items cost?", "如果 $a 件商品价值 ${a*b}，那么 $b 件价值多少？"), a*b*b/a, "Цена одной штуки равна ${a*b}/$a = $b.", "Unit price is ${a*b}/$a = $b.", "单价为 ${a*b}/$a = $b。")
            "mean" -> Generated(tr(lang, "Найди среднее арифметическое чисел $a, $b и $c.", "Find the mean of $a, $b and $c.", "求 $a、$b 和 $c 的平均数。"), (a+b+c)/3.0, "Среднее = сумма значений / количество значений.", "Mean = sum of values / number of values.", "平均数 = 数值总和 / 数值个数。")
            "linear" -> Generated(tr(lang, "Реши уравнение: x + $a = ${a+b}.", "Solve: x + $a = ${a+b}.", "解方程：x + $a = ${a+b}。"), b, "Перенеси $a вправо: x = ${a+b} − $a = $b.", "Subtract $a from both sides: x = $b.", "两边减去 $a，得到 x = $b。")
            "power" -> Generated(tr(lang, "Вычисли квадрат числа $a.", "Calculate the square of $a.", "计算 $a 的平方。"), a*a, "$a² = ${a*a}.", "$a² = ${a*a}.", "$a² = ${a*a}。")
            "speed" -> { val d = a*b; Generated(tr(lang, "Путник прошёл $d км за $b часов. Найди среднюю скорость.", "A traveller covers $d km in $b hours. Find average speed.", "行者在 $b 小时内走了 $d 千米。求平均速度。"), a, "v = s/t = $d/$b = $a км/ч.", "v = s/t = $d/$b = $a km/h.", "v = s/t = $d/$b = $a 千米/小时。") }
            "triangle" -> Generated(tr(lang, "Два угла треугольника равны $a° и $b°. Найди третий угол.", "Two angles of a triangle are $a° and $b°. Find the third.", "三角形两个角为 $a° 和 $b°，求第三个角。"), 180-a-b, "Сумма углов треугольника равна 180°.", "The angles in a triangle sum to 180°.", "三角形内角和为 180°。")
            "system" -> Generated(tr(lang, "Реши систему: x + y = ${a+b}, x − y = ${a-b}. Найди x.", "Solve: x + y = ${a+b}, x − y = ${a-b}. Find x.", "解方程组：x + y = ${a+b}，x − y = ${a-b}。求 x。"), a, "Сложи уравнения: 2x = ${2*a}, значит x = $a.", "Add equations: 2x = ${2*a}, so x = $a.", "两式相加：2x = ${2*a}，所以 x = $a。")
            "pythagoras" -> { val k = variant%4+1; Generated(tr(lang, "Катеты прямоугольного треугольника равны ${3*k} и ${4*k}. Найди гипотенузу.", "A right triangle has legs ${3*k} and ${4*k}. Find the hypotenuse.", "直角三角形两直角边为 ${3*k} 和 ${4*k}，求斜边。"), 5*k, "По теореме Пифагора c² = (3k)² + (4k)², поэтому c = 5k.", "By Pythagoras, c² = (3k)² + (4k)², so c = 5k.", "根据勾股定理，c² = (3k)² + (4k)²，因此 c = 5k。") }
            "probability" -> Generated(tr(lang, "В мешке $a красных и $b синих шаров. Сколько благоприятных исходов для красного шара?", "A bag has $a red and $b blue balls. How many outcomes are favourable to red?", "袋中有 $a 个红球和 $b 个蓝球。抽到红球的有利结果数是多少？"), a, "Благоприятных исходов столько, сколько красных шаров: $a.", "Favourable outcomes equal the number of red balls: $a.", "有利结果数等于红球数量：$a。")
            "quadratic" -> Generated(tr(lang, "Для x² − ${a+b}x + ${a*b} = 0 найди сумму корней.", "For x² − ${a+b}x + ${a*b} = 0, find the sum of roots.", "对于 x² − ${a+b}x + ${a*b} = 0，求根之和。"), a+b, "По теореме Виета сумма корней равна ${a+b}.", "By Vieta's formulas, the sum of roots is ${a+b}.", "根据韦达定理，根之和为 ${a+b}。")
            "similarity" -> Generated(tr(lang, "Коэффициент подобия равен $a. Сторона малого треугольника $b. Найди соответствующую большую сторону.", "Similarity scale is $a. A small triangle side is $b. Find the matching large side.", "相似比为 $a，小三角形边长为 $b。求对应大三角形边长。"), a*b, "Умножь соответствующую сторону на коэффициент подобия.", "Multiply the corresponding side by the scale factor.", "对应边长乘以相似比。")
            "trig" -> Generated(tr(lang, "Чему равно sin 30°?", "What is sin 30°?", "sin 30° 等于多少？"), 0.5, "sin 30° = 1/2.", "sin 30° = 1/2.", "sin 30° = 1/2。")
            "derivative" -> Generated(tr(lang, "Найди значение производной f(x)=x² в точке x=$a.", "Find the derivative of f(x)=x² at x=$a.", "求 f(x)=x² 在 x=$a 处的导数值。"), 2*a, "f'(x)=2x, поэтому f'($a)=${2*a}.", "f'(x)=2x, so f'($a)=${2*a}.", "f'(x)=2x，因此 f'($a)=${2*a}。")
            "vector" -> Generated(tr(lang, "Скалярное произведение векторов (1,$a) и ($b,1) равно…", "The dot product of vectors (1,$a) and ($b,1) is…", "向量 (1,$a) 与 ($b,1) 的点积为……"), a+b, "Перемножь соответствующие координаты и сложи: $b + $a.", "Multiply matching coordinates and add: $b + $a.", "对应坐标相乘后相加：$b + $a。")
            "log" -> { val exponent = variant%5+1; Generated(tr(lang, "Вычисли log₂(${1 shl exponent}).", "Calculate log₂(${1 shl exponent}).", "计算 log₂(${1 shl exponent})。"), exponent, "2 в степени $exponent равно ${1 shl exponent}.", "2 to the power $exponent equals ${1 shl exponent}.", "2 的 $exponent 次方等于 ${1 shl exponent}。") }
            "progression" -> Generated(tr(lang, "Арифметическая прогрессия: a₁=$a, d=$b. Найди a₄.", "Arithmetic sequence: a₁=$a, d=$b. Find a₄.", "等差数列：a₁=$a，公差 d=$b。求 a₄。"), a+3*b, "a₄ = a₁ + 3d = ${a+3*b}.", "a₄ = a₁ + 3d = ${a+3*b}.", "a₄ = a₁ + 3d = ${a+3*b}。")
            "integral" -> { val n = (variant%8+1)*2; Generated(tr(lang, "Вычисли ∫₀^${n} x dx.", "Evaluate ∫₀^${n} x dx.", "计算 ∫₀^${n} x dx。"), n*n/2, "Первообразная x — x²/2; подстановка границ даёт ${n*n/2}.", "An antiderivative of x is x²/2; evaluating gives ${n*n/2}.", "x 的原函数为 x²/2，代入上下限得到 ${n*n/2}。") }
            "limit" -> Generated(tr(lang, "Найди предел lim(x→$a) (x² − ${a*a})/(x − $a).", "Find lim(x→$a) (x² − ${a*a})/(x − $a).", "求 lim(x→$a) (x² − ${a*a})/(x − $a)。"), 2*a, "Разложи разность квадратов: (x−a)(x+a); предел равен 2a.", "Factor as (x−a)(x+a); the limit is 2a.", "因式分解为 (x−a)(x+a)，极限为 2a。")
            "combinatorics" -> { val n = a%8+4; Generated(tr(lang, "Сколькими способами можно выбрать 2 объекта из $n?", "How many ways can you choose 2 objects from $n?", "从 $n 个对象中选 2 个有多少种方法？"), n*(n-1)/2, "C(n,2)=n(n−1)/2 = ${n*(n-1)/2}.", "C(n,2)=n(n−1)/2 = ${n*(n-1)/2}.", "C(n,2)=n(n−1)/2 = ${n*(n-1)/2}。") }
            "matrix" -> Generated(tr(lang, "Найди определитель матрицы [[ $a, 1 ], [ 2, $b ]].", "Find det([[ $a, 1 ], [ 2, $b ]]).", "求矩阵 [[ $a, 1 ], [ 2, $b ]] 的行列式。"), a*b-2, "Определитель 2×2: ad−bc = $a·$b−2.", "For a 2×2 matrix, det = ad−bc = $a·$b−2.", "二阶行列式 ad−bc = $a·$b−2。")
            "complex" -> Generated(tr(lang, "Найди модуль комплексного числа 3 + 4i.", "Find the modulus of 3 + 4i.", "求复数 3 + 4i 的模。"), kotlin.math.sqrt((3*3+4*4).toDouble()).toInt(), "|z| = √(a²+b²).", "|z| = √(a²+b²).", "|z| = √(a²+b²)。")
            "statistics" -> Generated(tr(lang, "Выборка: $a, $b, $c. Найди сумму значений.", "Sample: $a, $b, $c. Find the sum.", "样本：$a、$b、$c。求总和。"), a+b+c, "Сложи все наблюдения: $a+$b+$c.", "Add all observations: $a+$b+$c.", "将所有观测值相加：$a+$b+$c。")
            "linear_algebra" -> Generated(tr(lang, "Матрица 2I имеет след…", "The trace of the matrix 2I is…", "矩阵 2I 的迹为……"), 4, "След единичной матрицы 2×2, умноженной на 2, равен 4.", "The trace of 2 times the 2×2 identity matrix is 4.", "2 倍 2×2 单位矩阵的迹为 4。")
            "differential" -> Generated(tr(lang, "Решение y'= $a y при y(0)=1: чему равно y(1) приблизительно?", "For y'= $a y and y(0)=1, what is y(1) approximately?", "若 y'= $a y 且 y(0)=1，y(1) 约为多少？"), (Math.exp(a.toDouble()).toInt()), "Решение y=e^($a x), поэтому y(1)=e^$a.", "Solution is y=e^($a x), so y(1)=e^$a.", "解为 y=e^($a x)，因此 y(1)=e^$a。")
            "series" -> Generated(tr(lang, "Сумма первых $a членов ряда 1+2+...+n равна…", "The sum 1+2+...+$a equals…", "前 $a 项 1+2+...+n 的和为……"), a*(a+1)/2, "Сумма первых n натуральных чисел n(n+1)/2.", "The sum of the first n integers is n(n+1)/2.", "前 n 个正整数之和为 n(n+1)/2。")
            "multivariable" -> Generated(tr(lang, "Для f(x,y)=x²+y² найди ∂f/∂x при x=$a.", "For f(x,y)=x²+y², find ∂f/∂x at x=$a.", "对于 f(x,y)=x²+y²，求 x=$a 时的偏导数 ∂f/∂x。"), 2*a, "∂f/∂x=2x.", "∂f/∂x=2x.", "∂f/∂x=2x。")
            "number_theory" -> Generated(tr(lang, "Найди НОД чисел ${a*6} и ${a*9}.", "Find gcd of ${a*6} and ${a*9}.", "求 ${a*6} 与 ${a*9} 的最大公因数。"), a*3, "НОД(6a,9a)=3a.", "gcd(6a,9a)=3a.", "gcd(6a,9a)=3a。")
            "inequality" -> Generated(tr(lang, "Если x ≥ $a и y ≥ $b, минимальное значение x+y равно…", "If x ≥ $a and y ≥ $b, the minimum of x+y is…", "若 x ≥ $a 且 y ≥ $b，则 x+y 的最小值为……"), a+b, "Минимум достигается при x=$a и y=$b.", "The minimum occurs at x=$a and y=$b.", "当 x=$a、y=$b 时取得最小值。")
            "angles" -> Generated(tr(lang, "Смежные углы: один равен $a°. Найди второй.", "A pair of supplementary angles: one is $a°. Find the other.", "一对补角中一个角为 $a°，求另一个角。"), 180-a, "Сумма смежных углов равна 180°.", "Supplementary angles sum to 180°.", "补角之和为 180°。")
            "geometry" -> Generated(tr(lang, "Площадь квадрата со стороной $a равна…", "The area of a square with side $a is…", "边长为 $a 的正方形面积为……"), a*a, "Площадь квадрата равна a².", "Square area is a².", "正方形面积为 a²。")
            "word_problem" -> {
                val boxes = a % 7 + 2
                val itemsPerBox = b % 8 + 3
                val extra = c % 5 + 1
                val answer = boxes * itemsPerBox + extra
                Generated(
                    tr(lang, "В библиотеку привезли $boxes коробок по $itemsPerBox книг и ещё $extra книг отдельно. Сколько книг всего?", "A library receives $boxes boxes with $itemsPerBox books each, plus $extra extra books. How many books are there?", "图书馆收到 $boxes 箱书，每箱 $itemsPerBox 本，另外还有 $extra 本。共有多少本？"),
                    answer,
                    "Сначала посчитай книги в коробках: $boxes × $itemsPerBox = ${boxes * itemsPerBox}. Затем прибавь $extra: всего $answer книг.",
                    "Multiply the books per box by the number of boxes, then add the extra $extra: $answer books.",
                    "先计算箱中书的数量，再加上另外的 $extra 本，共 $answer 本。"
                )
            }
            else -> Generated(tr(lang, "Для функции f(x)=x+$a найди f($b).", "For f(x)=x+$a, find f($b).", "对于函数 f(x)=x+$a，求 f($b)。"), a+b, "Подставь x=$b: f($b)=$b+$a.", "Substitute x=$b: f($b)=$b+$a.", "代入 x=$b：f($b)=$b+$a。")
        }
        return makeQuestion(Subject.MATH, grade, kind, generated.prompt, generated.answer.toDouble(), generated.er, generated.ee, generated.ez, family, variant, lang, curriculumCode, curriculumGrade, examGoal, institutionType)
    }

    private fun physicsQuestion(lang: Lang, grade: Int, family: Int, variant: Int, kind: String, curriculumCode: String, curriculumGrade: Int, examGoal: String, institutionType: String): Question {
        val m = 1 + (grade + family + variant) % 9
        val n = 2 + (grade*2 + family*3 + variant) % 8
        val t = 2 + variant % 6
        val generated = when (kind) {
            "distance" -> Generated(tr(lang, "Тело прошло $m м, затем ещё $n м. Какой путь оно прошло?", "An object travels $m m, then another $n m. What is the total distance?", "物体先走了 $m 米，又走了 $n 米。总路程是多少？"), m+n, "Путь равен сумме участков: $m+$n=${m+n} м.", "Total distance is the sum: $m+$n=${m+n} m.", "总路程为各段之和：$m+$n=${m+n} 米。")
            "length_convert" -> Generated(tr(lang, "Переведи $m см в миллиметры.", "Convert $m cm to millimetres.", "把 $m 厘米换算成毫米。"), m*10, "1 см = 10 мм.", "1 cm = 10 mm.", "1 厘米 = 10 毫米。")
            "time" -> Generated(tr(lang, "Сколько секунд в $m минутах?", "How many seconds are in $m minutes?", "$m 分钟有多少秒？"), m*60, "1 минута = 60 секунд.", "1 minute = 60 seconds.", "1 分钟 = 60 秒。")
            "mass" -> Generated(tr(lang, "Переведи $m кг в граммы.", "Convert $m kg to grams.", "把 $m 千克换算成克。"), m*1000, "1 кг = 1000 г.", "1 kg = 1000 g.", "1 千克 = 1000 克。")
            "temperature" -> Generated(tr(lang, "Температура была $m °C и выросла на $n °C. Какой стала температура?", "Temperature was $m °C and rose by $n °C. What is it now?", "温度原为 $m °C，上升了 $n °C。现在是多少？"), m+n, "Новая температура: $m+$n=${m+n} °C.", "New temperature: $m+$n=${m+n} °C.", "新温度：$m+$n=${m+n} °C。")
            "speed" -> Generated(tr(lang, "Автомобиль прошёл ${m*t} м за $t с. Найди скорость.", "A car travels ${m*t} m in $t s. Find its speed.", "汽车在 $t 秒内行驶了 ${m*t} 米。求速度。"), m, "v=s/t. Подставь значения и раздели путь на время.", "v=s/t. Divide distance by time.", "v=s/t。用路程除以时间。")
            "weight" -> Generated(tr(lang, "Масса тела $m кг. Найди вес, приняв g=10 Н/кг.", "An object has mass $m kg. Find its weight using g=10 N/kg.", "物体质量为 $m 千克，取 g=10 牛/千克，求重力。"), m*10, "P=mg=$m·10=${m*10} Н.", "W=mg=$m·10=${m*10} N.", "G=mg=$m·10=${m*10} 牛。")
            "force" -> Generated(tr(lang, "Масса $m кг, ускорение $n м/с². Найди силу.", "Mass is $m kg and acceleration is $n m/s². Find the force.", "质量为 $m 千克，加速度为 $n 米/秒²。求力。"), m*n, "F=ma=$m·$n=${m*n} Н.", "F=ma=$m·$n=${m*n} N.", "F=ma=$m·$n=${m*n} 牛。")
            "density" -> Generated(tr(lang, "Масса тела ${m*n} г, объём $n см³. Найди плотность.", "Mass is ${m*n} g and volume is $n cm³. Find density.", "物体质量为 ${m*n} 克，体积为 $n 立方厘米。求密度。"), m, "ρ=m/V=${m*n}/$n=$m г/см³.", "ρ=m/V=${m*n}/$n=$m g/cm³.", "ρ=m/V=${m*n}/$n=$m 克/立方厘米。")
            "pressure" -> Generated(tr(lang, "Сила $m Н действует на площадь $n м². Найди давление.", "A force of $m N acts on an area of $n m². Find pressure.", "$m 牛的力作用在 $n 平方米面积上。求压强。"), m.toDouble()/n, "p=F/S.", "p=F/A. Use the stated values and units.", "p=F/S。代入给定数值和单位。")
            "work" -> Generated(tr(lang, "Сила $m Н перемещает тело на $n м. Найди работу.", "A force of $m N moves an object $n m. Find the work.", "$m 牛的力使物体移动 $n 米。求功。"), m*n, "A=Fs=$m·$n=${m*n} Дж.", "W=Fs=$m·$n=${m*n} J.", "W=Fs=$m·$n=${m*n} 焦。")
            "power" -> Generated(tr(lang, "Работа ${m*n} Дж выполнена за $n с. Найди мощность.", "Work of ${m*n} J is done in $n s. Find power.", "${m*n} 焦的功在 $n 秒内完成。求功率。"), m, "P=A/t=${m*n}/$n=$m Вт.", "P=W/t=${m*n}/$n=$m W.", "P=W/t=${m*n}/$n=$m 瓦。")
            "energy" -> Generated(tr(lang, "Тело массой $m кг подняли на $n м. Найди ΔE, g=10 Н/кг.", "A $m kg object is lifted $n m. Find ΔE using g=10 N/kg.", "质量为 $m 千克的物体升高 $n 米。取 g=10 牛/千克，求势能变化。"), m*n*10, "ΔE=mgh=$m·10·$n=${m*n*10} Дж.", "ΔE=mgh=$m·10·$n=${m*n*10} J.", "ΔE=mgh=$m·10·$n=${m*n*10} 焦。")
            "acceleration" -> Generated(tr(lang, "Скорость выросла с 0 до ${m*n} м/с за $n с. Найди ускорение.", "Speed increases from 0 to ${m*n} m/s in $n s. Find acceleration.", "速度在 $n 秒内从 0 增加到 ${m*n} 米/秒。求加速度。"), m, "a=Δv/t=${m*n}/$n=$m м/с².", "a=Δv/t=${m*n}/$n=$m m/s².", "a=Δv/t=${m*n}/$n=$m 米/秒²。")
            "heat" -> Generated(tr(lang, "Для нагрева $m кг воды на 1 °C при c=4200 Дж/(кг·°C) найди Q.", "Find heat Q to warm $m kg of water by 1 °C (c=4200 J/kg°C).", "将 $m 千克水升温 1 °C，水的比热容为 4200 焦/(千克·°C)，求 Q。"), m*4200, "Q=cmΔT=4200·$m·1=${m*4200} Дж.", "Q=cmΔT=4200·$m·1=${m*4200} J.", "Q=cmΔT=4200·$m·1=${m*4200} 焦。")
            "ohm", "voltage" -> Generated(tr(lang, "Через сопротивление $n Ом проходит ток $m А. Найди напряжение.", "Current $m A flows through resistance $n Ω. Find voltage.", "电流 $m 安培通过 $n 欧姆电阻。求电压。"), m*n, "U=IR=$m·$n=${m*n} В.", "U=IR=$m·$n=${m*n} V.", "U=IR=$m·$n=${m*n} 伏。")
            "wave" -> Generated(tr(lang, "Волна проходит ${m*n} м за $n с. Найди скорость распространения.", "A wave travels ${m*n} m in $n s. Find its speed.", "波在 $n 秒内传播了 ${m*n} 米。求波速。"), m, "v=s/t=${m*n}/$n=$m м/с.", "v=s/t=${m*n}/$n=$m m/s.", "v=s/t=${m*n}/$n=$m 米/秒。")
            "reflection" -> Generated(tr(lang, "Угол падения света равен $m°. Чему равен угол отражения?", "The angle of incidence is $m°. What is the angle of reflection?", "入射角为 $m°，反射角是多少？"), m, "По закону отражения угол отражения равен углу падения.", "The angle of reflection equals the angle of incidence.", "根据反射定律，反射角等于入射角。")
            "resistance" -> Generated(tr(lang, "Напряжение $m В, ток $n А. Найди сопротивление.", "Voltage is $m V and current is $n A. Find resistance.", "电压为 $m 伏，电流为 $n 安。求电阻。"), m.toDouble()/n, "R=U/I.", "Use Ohm's law R=U/I for the given values.", "根据欧姆定律 R=U/I。")
            "electric_power" -> Generated(tr(lang, "Напряжение $m В и ток $n А. Найди электрическую мощность.", "Voltage is $m V and current is $n A. Find electric power.", "电压为 $m 伏，电流为 $n 安。求电功率。"), m*n, "P=UI=$m·$n=${m*n} Вт.", "P=UI=$m·$n=${m*n} W.", "P=UI=$m·$n=${m*n} 瓦。")
            "momentum" -> Generated(tr(lang, "Масса $m кг, скорость $n м/с. Найди импульс тела.", "Mass is $m kg and speed is $n m/s. Find momentum.", "质量为 $m 千克，速度为 $n 米/秒。求动量。"), m*n, "p=mv=$m·$n=${m*n} кг·м/с.", "p=mv=$m·$n=${m*n} kg·m/s.", "p=mv=$m·$n=${m*n} 千克·米/秒。")
            "efficiency" -> Generated(tr(lang, "Полезная работа $m Дж, затраченная $n*10 Дж. Найди КПД в процентах.", "Useful work is $m J, input work is ${n*10} J. Find efficiency.", "有用功为 $m 焦，输入功为 ${n*10} 焦。求效率百分比。"), (m*100/(n*10)).coerceAtMost(100), "η=Aпол/Aзат·100%.", "η=Wout/Win·100%.", "η=W有用/W输入·100%。")
            "kinematics" -> Generated(tr(lang, "Тело стартует из покоя с ускорением $m м/с². Какой путь пройдёт за $n с?", "An object starts from rest with acceleration $m m/s². Distance in $n s?", "物体从静止开始，以 $m 米/秒² 加速。$n 秒内走多远？"), m*n*n/2.0, "s=at²/2=$m·$n²/2.", "s=at²/2=$m·$n²/2.", "s=at²/2=$m·$n²/2。")
            "coulomb", "electrostatics" -> Generated(tr(lang, "Два заряда по $m мкКл на расстоянии $n см. Как зависит сила при удвоении расстояния?", "Two charges are separated by $n cm. What happens to force if distance doubles?", "两个电荷相距 $n 厘米。距离加倍时，作用力如何变化？"), 4, "По закону Кулона сила обратно пропорциональна квадрату расстояния: станет в 4 раза меньше.", "By Coulomb's law, force is inversely proportional to distance squared: it becomes one quarter.", "根据库仑定律，力与距离平方成反比：变为四分之一。")
            "field" -> Generated(tr(lang, "На заряд $m Кл действует сила ${m*n} Н. Найди напряжённость поля.", "A charge of $m C experiences a force of ${m*n} N. Find field strength.", "$m 库仑电荷受到 ${m*n} 牛的力。求场强。"), n, "E=F/q=${m*n}/$m=$n Н/Кл.", "E=F/q=${m*n}/$m=$n N/C.", "E=F/q=${m*n}/$m=$n 牛/库。")
            "capacitance" -> Generated(tr(lang, "Заряд $m Кл при напряжении $n В. Найди ёмкость.", "Charge is $m C at voltage $n V. Find capacitance.", "电荷量为 $m 库仑，电压为 $n 伏。求电容。"), m.toDouble()/n, "C=q/U.", "Use C=q/U; evaluate the ratio for the given values.", "使用 C=q/U，计算给定数值的比值。")
            "photon" -> Generated(tr(lang, "Если частота света удваивается, как изменится энергия фотона?", "If light frequency doubles, how does photon energy change?", "如果光的频率加倍，光子能量如何变化？"), 2, "E=hf, энергия прямо пропорциональна частоте и удвоится.", "E=hf; energy is proportional to frequency and doubles.", "E=hf，能量与频率成正比，因此加倍。")
            "mechanics", "olympiad_mechanics" -> Generated(tr(lang, "Тело массой $m кг движется со скоростью $n м/с. Найди кинетическую энергию.", "An object of mass $m kg moves at $n m/s. Find kinetic energy.", "质量为 $m 千克的物体以 $n 米/秒运动。求动能。"), m*n*n/2, "Eк=mv²/2.", "Kinetic energy is mv²/2.", "动能为 mv²/2。")
            "thermodynamics" -> Generated(tr(lang, "Тело получило $m кДж теплоты и совершило $n кДж работы. Найди изменение внутренней энергии.", "A body receives $m kJ of heat and does $n kJ of work. Find its internal-energy change.", "物体吸收 $m 千焦热量并对外做功 $n 千焦。求内能变化。"), m-n, "По первому началу термодинамики ΔU=Q−A.", "First law: ΔU=Q−W.", "热力学第一定律：ΔU=Q−W。")
            "electricity", "circuits" -> Generated(tr(lang, "Два резистора $m Ом и $n Ом соединены последовательно. Найди общее сопротивление.", "Two resistors of $m Ω and $n Ω are in series. Find total resistance.", "两个电阻分别为 $m 欧和 $n 欧，串联后总电阻是多少？"), m+n, "При последовательном соединении сопротивления складываются.", "Resistances add in series.", "串联电阻相加。")
            "optics" -> Generated(tr(lang, "Собирающая линза имеет фокусное расстояние 0,1 м. Найди оптическую силу.", "A converging lens has focal length 0.1 m. Find optical power.", "凸透镜焦距为 0.1 米。求屈光度。"), 10, "D=1/f=10 дптр.", "D=1/f=10 dioptres.", "D=1/f=10 屈光度。")
            "oscillation" -> Generated(tr(lang, "Период колебаний равен $n с. Найди частоту.", "The oscillation period is $n s. Find frequency.", "振动周期为 $n 秒。求频率。"), 1.0/n, "ν=1/T.", "f=1/T.", "f=1/T。")
            "electromagnetism" -> Generated(tr(lang, "Заряд $m Кл движется со скоростью $n м/с перпендикулярно полю 1 Тл. Найди силу Лоренца.", "A $m C charge moves at $n m/s perpendicular to a 1 T field. Find magnetic force.", "$m 库仑电荷以 $n 米/秒垂直于 1 特斯拉磁场运动。求洛伦兹力。"), m*n, "F=qvB.", "F=qvB.", "F=qvB。")
            "quantum" -> Generated(tr(lang, "Частота фотона увеличилась в $n раз. Во сколько раз изменилась энергия?", "Photon frequency increases by a factor of $n. By what factor does energy change?", "光子频率增加为原来的 $n 倍，能量变化为多少倍？"), n, "E=hf, энергия пропорциональна частоте.", "E=hf, so energy is proportional to frequency.", "E=hf，能量与频率成正比。")
            "waves" -> Generated(tr(lang, "Волна со скоростью $m м/с имеет длину $n м. Найди частоту.", "A wave travels at $m m/s with wavelength $n m. Find frequency.", "波速为 $m 米/秒，波长为 $n 米。求频率。"), m.toDouble()/n, "f=v/λ.", "f=v/λ.", "f=v/λ。")
            "lens" -> Generated(tr(lang, "Фокусное расстояние собирающей линзы 10 см. Оптическая сила в диоптриях?", "A converging lens has focal length 10 cm. Find optical power in dioptres.", "凸透镜焦距为 10 厘米。求屈光度。"), 10, "D=1/f; 10 см = 0,1 м, поэтому D=10 дптр.", "D=1/f; 10 cm = 0.1 m, so D=10 dioptres.", "D=1/f；10 厘米 = 0.1 米，因此 D=10 屈光度。")
            "experiment" -> {
                val cartMass = m
                val addedMass = n
                val acceleration = t
                val totalMass = cartMass + addedMass
                val force = totalMass * acceleration
                Generated(
                    tr(lang, "В лабораторной работе тележку массой $cartMass кг соединили с грузом $addedMass кг. При ускорении $acceleration м/с² найди результирующую силу.", "In a lab, a $cartMass kg cart is connected to a $addedMass kg load. At $acceleration m/s² acceleration, find the resultant force.", "实验中，一辆质量为 $cartMass 千克的小车连接了一个 $addedMass 千克的砝码。加速度为 $acceleration 米/秒²，求合力。"),
                    force,
                    "Сложи массы: $cartMass + $addedMass = $totalMass кг. Затем F=ma=$totalMass × $acceleration = $force Н.",
                    "Add the masses to get $totalMass kg, then use F=ma=$totalMass × $acceleration = $force N.",
                    "先求总质量 $totalMass 千克，再用 F=ma=$totalMass × $acceleration，得到 $force 牛。"
                )
            }
            else -> Generated(tr(lang, "Для физической модели с параметрами $m и $n найди произведение величин.", "For a physical model with parameters $m and $n, find their product.", "物理模型参数为 $m 和 $n，求它们的乘积。"), m*n, "Подставь заданные значения в соответствующую формулу модели.", "Substitute the given values into the model's formula.", "将给定数值代入模型公式。")
        }
        return makeQuestion(Subject.PHYSICS, grade, kind, generated.prompt, generated.answer.toDouble(), generated.er, generated.ee, generated.ez, family, variant, lang, curriculumCode, curriculumGrade, examGoal, institutionType)
    }

    private fun makeQuestion(subject: Subject, grade: Int, kind: String, prompt: String, answer: Double, er: String, ee: String, ez: String, family: Int, variant: Int, lang: Lang, curriculumCode: String, curriculumGrade: Int, examGoal: String, institutionType: String): Question {
        val clean = if (answer.isFinite()) answer else 0.0
        val delta = maxOf(1.0, kotlin.math.abs(clean) * 0.15)
        val candidates = mutableListOf(clean, clean + delta, clean - delta, clean * 2.0 + 1.0)
        val options = candidates.map { format(it) }.distinct().toMutableList()
        var filler = 1
        while (options.size < 4) { options.add(format(clean + delta * (++filler))) }
        val ordered = options.take(4).mapIndexed { index, value -> index to value }
            .sortedBy { ((it.first * 7 + grade * 3 + family * 5 + variant) % 11) }
        val correct = ordered.indexOfFirst { it.second == format(clean) }
        val difficulty = when { grade <= 3 -> 1 + variant % 2; grade <= 6 -> 2 + variant % 2; grade <= 9 -> 3 + variant % 2; grade <= 11 -> 4 + variant % 2; else -> 5 }
        val exam = EducationCurriculum.examTracks(curriculumCode, institutionType, subject, curriculumGrade, examGoal)
        return Question(
            prompt = prompt,
            choices = ordered.map { it.second },
            correct = correct,
            explanation = when (lang) { Lang.RU -> er; Lang.EN -> ee; Lang.ZH -> ez },
            grade = grade,
            topic = kind,
            difficulty = difficulty,
            skill = "${subject.name.lowercase()}.${kind}",
            standard = EducationCurriculum.standardTag(curriculumCode, institutionType, curriculumGrade),
            examTracks = exam,
            misconceptionTags = RussianCurriculum.misconceptionTags(subject, kind),
            estimatedSeconds = when { grade <= 3 -> 25; grade <= 6 -> 40; grade <= 9 -> 55; else -> 75 },
            questionId = listOf(
                curriculumCode, institutionType, curriculumGrade, examGoal, subject.name, grade, kind, variant
            ).joinToString(":"),
            curriculumCode = curriculumCode,
            curriculumGrade = curriculumGrade,
            examGoal = examGoal,
            institutionType = institutionType
        )
    }

    private fun format(value: Double): String = if (kotlin.math.abs(value - value.toLong()) < 0.000001) value.toLong().toString() else "%.2f".format(java.util.Locale.US, value)
    private fun gcd(a: Int, b: Int): Int = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)

    private data class Generated(val prompt: String, val answer: Number, val er: String, val ee: String, val ez: String)
}


/** Russian school-stage and exam-track metadata based on official FIPI / FGOS structure. */
internal object RussianCurriculum {
    fun standardTag(grade: Int): String = when (grade) {
        in 1..4 -> "RU-FGOS-NOO-G$grade"
        in 5..9 -> "RU-FGOS-OOO-G$grade"
        in 10..11 -> "RU-FGOS-SOO-G$grade"
        12 -> "RU-SPO-FOUNDATION"
        13 -> "RU-UNIVERSITY-FOUNDATION"
        else -> "RU-OLYMPIAD"
    }

    fun examTracks(subject: Subject, grade: Int): List<String> = when (grade) {
        in 1..3 -> listOf("RU-FGOS-NOO")
        4 -> listOf("RU-FGOS-NOO", "ВПР-подобная практика")
        in 5..8 -> listOf("RU-FGOS-OOO", "ВПР-подобная практика")
        9 -> listOf("RU-FGOS-OOO", "ОГЭ-2027", "ГИА-9")
        10 -> listOf("RU-FGOS-SOO", "ЕГЭ-2027: подготовка")
        11 -> if (subject == Subject.MATH) {
            listOf("RU-FGOS-SOO", "ЕГЭ-2027: базовая математика", "ЕГЭ-2027: профильная математика")
        } else {
            listOf("RU-FGOS-SOO", "ЕГЭ-2027: физика")
        }
        12 -> listOf("Российское СПО: фундаментальная подготовка")
        13 -> listOf("Университетская подготовка")
        else -> listOf("Олимпиадная подготовка")
    }

    fun misconceptionTags(subject: Subject, kind: String): List<String> = when {
        kind in setOf("add", "subtract", "negative") -> listOf("sign_error", "place_value_error")
        kind in setOf("fraction", "fraction_add", "percent", "ratio", "proportion") -> listOf("fraction_model_error", "proportion_error")
        kind in setOf("linear", "system", "quadratic") -> listOf("inverse_operation_error", "equation_balance_error")
        kind in setOf("area", "perimeter", "volume", "triangle", "geometry", "pythagoras") -> listOf("formula_selection_error", "unit_error")
        kind in setOf("speed", "distance", "acceleration", "kinematics", "force", "work", "power", "energy") ->
            listOf("formula_substitution_error", "unit_conversion_error")
        kind in setOf("ohm", "voltage", "resistance", "electric_power", "electricity", "coulomb", "field") ->
            listOf("formula_rearrangement_error", "unit_prefix_error")
        else -> listOf(
            if (subject == Subject.MATH) "algebraic_transformation_error" else "physical_model_error",
            "formula_substitution_error"
        )
    }
}


/** Curriculum tags are descriptive routing metadata; generated questions are not official exam papers. */
internal object EducationCurriculum {
    fun standardTag(countryCode: String, institutionType: String, grade: Int): String {
        if (institutionType == "COLLEGE") {
            return when (countryCode) {
                "RO" -> "RO-VET-COURSE-$grade"
                "INTL" -> "INTL-VOCATIONAL-YEAR-$grade"
                else -> "RU-SPO-COURSE-$grade"
            }
        }
        if (institutionType == "UNIVERSITY") {
            return when (countryCode) {
                "RO" -> "RO-UNIVERSITY-YEAR-$grade"
                "INTL" -> "INTL-UNIVERSITY-YEAR-$grade"
                else -> "RU-UNIVERSITY-YEAR-$grade"
            }
        }
        return when (countryCode) {
            "RO" -> when (grade) {
                0 -> "RO-PREPARATORY"
                in 1..4 -> "RO-PRIMARY-G$grade"
                in 5..8 -> "RO-LOWER-SECONDARY-G$grade"
                in 9..12 -> "RO-UPPER-SECONDARY-G$grade"
                else -> "RO-FURTHER-EDUCATION"
            }
            "INTL" -> "INTL-GRADE-$grade"
            else -> RussianCurriculum.standardTag(grade)
        }
    }

    fun examTracks(countryCode: String, institutionType: String, subject: Subject, grade: Int, goal: String): List<String> {
        val base = when {
            institutionType == "COLLEGE" -> listOf(if (countryCode == "RO") "RO-VET-CURRICULUM" else "VOCATIONAL-COLLEGE-CURRICULUM")
            institutionType == "UNIVERSITY" -> listOf("UNIVERSITY-CURRICULUM")
            countryCode == "RO" -> buildList {
                add("RO-NATIONAL-CURRICULUM")
                if (grade == 8) add("RO-LOWER-SECONDARY-ASSESSMENT-PRACTICE")
                if (grade in 11..12 || goal == "BAC") add("RO-BACCALAUREATE-PRACTICE")
            }
            countryCode == "INTL" -> listOf("INTERNATIONAL-CURRICULUM")
            else -> RussianCurriculum.examTracks(subject, grade)
        }
        val goalTag = when (goal) {
            "OGE_EGE" -> "RU-OGE-EGE-PRACTICE"
            "BAC" -> "RO-BACCALAUREATE-PRACTICE"
            "IB" -> "IB-STYLE-PRACTICE"
            "OLYMPIAD" -> "OLYMPIAD-PRACTICE"
            "UNIVERSITY" -> "UNIVERSITY-ENTRY-PRACTICE"
            "SCHOOL" -> "SCHOOL-CURRICULUM-PRACTICE"
            else -> null
        }
        return (base + listOfNotNull(goalTag)).distinct()
    }
}
