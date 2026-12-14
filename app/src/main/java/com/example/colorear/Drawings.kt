package com.example.colorear

import android.graphics.Color
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** Una parte del dibujo: su forma y el color con el que se pinta. */
class Part(val path: Path, val color: Int)

class Drawing(val name: String, val parts: List<Part>)

/** Todos los dibujos están definidos en un lienzo de 100 x 100. */
object Drawings {

    private val RED = Color.rgb(229, 57, 53)
    private val GREEN = Color.rgb(67, 160, 71)
    private val YELLOW = Color.rgb(255, 214, 0)
    private val BROWN = Color.rgb(141, 100, 80)
    private val BLUE = Color.rgb(100, 181, 246)
    private val ORANGE = Color.rgb(255, 152, 0)
    private val BEIGE = Color.rgb(255, 236, 179)
    private val PINK = Color.rgb(248, 187, 208)
    private val CHEEK = Color.rgb(255, 138, 160)
    private val MOUTH = Color.rgb(194, 24, 91)
    private val LIGHT_GREEN = Color.rgb(165, 214, 167)
    private val DARK = Color.rgb(55, 45, 45)
    private val TAN = Color.rgb(215, 170, 125)
    private val PIG = Color.rgb(255, 182, 193)
    private val PIG2 = Color.rgb(244, 143, 177)
    private val GOLD = Color.rgb(255, 204, 128)
    private val NAVY = Color.rgb(69, 90, 100)
    private val BELLY = Color.rgb(236, 239, 241)
    private val CREAM = Color.rgb(225, 245, 254)
    private val SKY = Color.rgb(129, 212, 250)
    private val PURPLE = Color.rgb(171, 71, 188)
    private val CORAL = Color.rgb(255, 112, 67)
    private val EYEWHITE = Color.rgb(224, 247, 250)

    // ---------- Herramientas para construir formas ----------

    private fun circle(cx: Float, cy: Float, r: Float) =
        Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }

    private fun oval(l: Float, t: Float, r: Float, b: Float) =
        Path().apply { addOval(RectF(l, t, r, b), Path.Direction.CW) }

    private fun rect(l: Float, t: Float, r: Float, b: Float) =
        Path().apply { addRect(l, t, r, b, Path.Direction.CW) }

    /** Polígono con las esquinas redondeadas (radio rd). */
    private fun roundPoly(rd: Float, vararg p: Float): Path {
        val n = p.size / 2
        val path = Path()
        for (i in 0 until n) {
            val cx = p[2 * i]; val cy = p[2 * i + 1]
            val pi = (i + n - 1) % n
            val ni = (i + 1) % n
            val px = p[2 * pi]; val py = p[2 * pi + 1]
            val nx = p[2 * ni]; val ny = p[2 * ni + 1]
            val d1 = hypot(px - cx, py - cy)
            val d2 = hypot(nx - cx, ny - cy)
            val r1 = min(rd, d1 / 2f)
            val r2 = min(rd, d2 / 2f)
            val ax = cx + (px - cx) / d1 * r1
            val ay = cy + (py - cy) / d1 * r1
            val bx = cx + (nx - cx) / d2 * r2
            val by = cy + (ny - cy) / d2 * r2
            if (i == 0) path.moveTo(ax, ay) else path.lineTo(ax, ay)
            path.quadTo(cx, cy, bx, by)
        }
        path.close()
        return path
    }

    private fun combine(a: Path, b: Path, op: Path.Op): Path {
        val r = Path()
        r.op(a, b, op)
        return r
    }

    private fun union(vararg ps: Path): Path {
        var r = Path(ps[0])
        for (i in 1 until ps.size) r = combine(r, ps[i], Path.Op.UNION)
        return r
    }

    private fun minus(a: Path, vararg bs: Path): Path {
        var r = a
        for (b in bs) r = combine(r, b, Path.Op.DIFFERENCE)
        return r
    }

    private fun intersect(a: Path, b: Path) = combine(a, b, Path.Op.INTERSECT)

    private fun smile(l: Float, t: Float, r: Float, b: Float) =
        Path().apply {
            arcTo(RectF(l, t, r, b), 0f, 180f)
            close()
        }

    /** Carita kawaii: ojos, mejillas, sonrisa y (opcional) nariz. */
    private class Face(val parts: List<Part>) {
        val holes: Array<Path> get() = parts.map { it.path }.toTypedArray()
    }

    private fun face(
        cx: Float, ey: Float, spread: Float, cheekSpread: Float,
        s: Float = 1f, mouth: Boolean = true, nose: Boolean = false
    ): Face {
        val l = mutableListOf<Part>()
        l.add(Part(circle(cx - spread, ey, 3.6f * s), DARK))
        l.add(Part(circle(cx + spread, ey, 3.6f * s), DARK))
        l.add(Part(circle(cx - cheekSpread, ey + 7f * s, 4f * s), CHEEK))
        l.add(Part(circle(cx + cheekSpread, ey + 7f * s, 4f * s), CHEEK))
        if (mouth) l.add(Part(smile(cx - 3.5f * s, ey + 3.5f * s, cx + 3.5f * s, ey + 10.5f * s), MOUTH))
        if (nose) l.add(Part(circle(cx, ey + 3.2f * s, 2.2f * s), MOUTH))
        return Face(l)
    }

    // ---------- Lista de dibujos ----------

    val all: List<Drawing> by lazy {
        listOf(
            flower(), star(), house(), sun(), tree(),
            fish(), cat(), dog(), chick(), turtle(), rabbit(), ladybug(),
            pig(), bear(), frog(), penguin(), whale(), butterfly(), bee()
        )
    }

    private fun flower(): Drawing {
        val circles = (0 until 5).map { i ->
            val a = Math.toRadians(-90.0 + 72.0 * i)
            circle(50f + 17f * cos(a).toFloat(), 34f + 17f * sin(a).toFloat(), 14f)
        }
        val petalsAll = union(*circles.toTypedArray())
        val center = circle(50f, 34f, 11f)
        val f = face(50f, 31.5f, 4.5f, 7.3f, s = 0.6f)
        val stemRect = rect(46f, 46f, 54f, 93f)
        val parts = mutableListOf(
            Part(minus(petalsAll, center), RED),
            Part(minus(center, *f.holes), YELLOW),
            Part(minus(stemRect, petalsAll, center), GREEN),
            Part(minus(oval(24f, 66f, 48f, 80f), stemRect), GREEN),
            Part(minus(oval(52f, 74f, 76f, 88f), stemRect), GREEN)
        )
        parts.addAll(f.parts)
        return Drawing("Flor", parts)
    }

    private fun star(): Drawing {
        val pts = FloatArray(20)
        for (i in 0 until 10) {
            val a = Math.toRadians(-90.0 + 36.0 * i)
            val r = if (i % 2 == 0) 44f else 25f
            pts[2 * i] = 50f + r * cos(a).toFloat()
            pts[2 * i + 1] = 54f + r * sin(a).toFloat()
        }
        val f = face(50f, 50f, 8f, 15f)
        val parts = mutableListOf(Part(minus(roundPoly(11f, *pts), *f.holes), YELLOW))
        parts.addAll(f.parts)
        return Drawing("Estrella", parts)
    }

    private fun house(): Drawing {
        val roof = roundPoly(10f, 10f, 54f, 50f, 14f, 90f, 54f)
        val door = union(rect(44f, 72f, 58f, 90f), circle(51f, 72f, 7f))
        val winL = circle(32f, 66f, 8f)
        val winR = circle(68f, 66f, 8f)
        val wallAll = roundPoly(8f, 20f, 50f, 80f, 50f, 80f, 90f, 20f, 90f)
        val wall = minus(wallAll, roof, door, winL, winR)
        val chimney = minus(roundPoly(3f, 66f, 22f, 76f, 22f, 76f, 44f, 66f, 44f), roof)
        return Drawing(
            "Casa",
            listOf(
                Part(wall, BEIGE),
                Part(roof, RED),
                Part(chimney, ORANGE),
                Part(door, BROWN),
                Part(winL, BLUE),
                Part(winR, BLUE)
            )
        )
    }

    private fun sun(): Drawing {
        val disc = circle(50f, 50f, 24f)
        val f = face(50f, 46f, 9f, 16f)
        val parts = mutableListOf(Part(minus(disc, *f.holes), YELLOW))
        for (i in 0 until 8) {
            val a = Math.toRadians(45.0 * i)
            val ca = cos(a).toFloat()
            val sa = sin(a).toFloat()
            val bx = 50f + ca * 20f
            val by = 50f + sa * 20f
            val w = 7f
            val ray = roundPoly(
                5.5f,
                bx - sa * w, by + ca * w,
                50f + ca * 45f, 50f + sa * 45f,
                bx + sa * w, by - ca * w
            )
            parts.add(Part(minus(ray, disc), ORANGE))
        }
        parts.addAll(f.parts)
        return Drawing("Sol", parts)
    }

    private fun tree(): Drawing {
        val crownAll = union(
            circle(50f, 32f, 20f), circle(30f, 46f, 16f),
            circle(70f, 46f, 16f), circle(50f, 52f, 18f)
        )
        val trunkAll = roundPoly(5f, 43f, 56f, 57f, 56f, 61f, 92f, 39f, 92f)
        val f = face(50f, 42f, 10f, 18f)
        val apples = listOf(circle(38f, 26f, 4f), circle(64f, 28f, 4f), circle(50f, 63f, 4f))
        val crown = minus(crownAll, *f.holes, *apples.toTypedArray())
        val parts = mutableListOf(
            Part(crown, GREEN),
            Part(minus(trunkAll, crownAll), BROWN)
        )
        apples.forEach { parts.add(Part(it, RED)) }
        parts.addAll(f.parts)
        return Drawing("Árbol", parts)
    }

    private fun fish(): Drawing {
        val bodyAll = oval(12f, 32f, 76f, 72f)
        val eye = circle(34f, 47f, 5f)
        val cheek = circle(32f, 59f, 4.3f)
        val mouth = smile(17f, 52f, 25f, 60f)
        val body = minus(bodyAll, eye, cheek, mouth)
        val tail = minus(roundPoly(10f, 68f, 52f, 94f, 28f, 94f, 76f), bodyAll)
        val fin = minus(roundPoly(8f, 32f, 40f, 48f, 16f, 64f, 40f), bodyAll)
        return Drawing(
            "Pez",
            listOf(
                Part(body, ORANGE), Part(tail, RED), Part(fin, RED),
                Part(eye, DARK), Part(cheek, CHEEK), Part(mouth, MOUTH),
                Part(circle(12f, 24f, 3.5f), BLUE), Part(circle(22f, 14f, 2.5f), BLUE)
            )
        )
    }

    private fun cat(): Drawing {
        val headAll = oval(16f, 36f, 84f, 86f)
        val muzzle = oval(38f, 58f, 62f, 74f)
        val nose = roundPoly(1.2f, 46.5f, 61f, 53.5f, 61f, 50f, 65f)
        val mouth = smile(46f, 62f, 54f, 70f)
        val eyeL = circle(36f, 52f, 4.5f)
        val eyeR = circle(64f, 52f, 4.5f)
        val cheekL = circle(25f, 64f, 5f)
        val cheekR = circle(75f, 64f, 5f)
        val head = minus(headAll, eyeL, eyeR, cheekL, cheekR, muzzle)

        val outerL = roundPoly(10f, 16f, 54f, 20f, 18f, 50f, 38f)
        val innerL = roundPoly(5f, 24f, 48f, 26f, 28f, 41f, 38f)
        val outerR = roundPoly(10f, 84f, 54f, 80f, 18f, 50f, 38f)
        val innerR = roundPoly(5f, 76f, 48f, 74f, 28f, 59f, 38f)

        return Drawing(
            "Gato",
            listOf(
                Part(head, ORANGE),
                Part(minus(outerL, headAll, innerL), ORANGE),
                Part(minus(outerR, headAll, innerR), ORANGE),
                Part(minus(innerL, headAll), PINK),
                Part(minus(innerR, headAll), PINK),
                Part(minus(muzzle, nose, mouth), BEIGE),
                Part(nose, MOUTH), Part(mouth, MOUTH),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun chick(): Drawing {
        val bodyAll = circle(50f, 56f, 36f)
        val beak = roundPoly(2f, 43f, 56f, 57f, 56f, 50f, 64f)
        val eyeL = circle(36f, 48f, 4.5f)
        val eyeR = circle(64f, 48f, 4.5f)
        val cheekL = circle(26f, 58f, 5f)
        val cheekR = circle(74f, 58f, 5f)
        val body = minus(bodyAll, eyeL, eyeR, cheekL, cheekR, beak)
        return Drawing(
            "Pollito",
            listOf(
                Part(body, YELLOW),
                Part(minus(oval(44f, 8f, 56f, 26f), bodyAll), YELLOW),
                Part(minus(oval(4f, 52f, 24f, 74f), bodyAll), ORANGE),
                Part(minus(oval(76f, 52f, 96f, 74f), bodyAll), ORANGE),
                Part(minus(oval(33f, 88f, 47f, 97f), bodyAll), ORANGE),
                Part(minus(oval(53f, 88f, 67f, 97f), bodyAll), ORANGE),
                Part(beak, ORANGE),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun turtle(): Drawing {
        val shellAll = oval(14f, 26f, 80f, 82f)
        val hex = roundPoly(6f, 47f, 40f, 59f, 47f, 59f, 61f, 47f, 68f, 35f, 61f, 35f, 47f)
        val headAll = circle(86f, 58f, 13f)
        val eye = circle(91f, 53f, 3f)
        val cheek = circle(82f, 64f, 3.6f)
        val head = minus(headAll, shellAll, eye, cheek)
        return Drawing(
            "Tortuga",
            listOf(
                Part(minus(shellAll, hex), GREEN),
                Part(hex, BROWN),
                Part(head, LIGHT_GREEN),
                Part(minus(oval(22f, 70f, 42f, 92f), shellAll), LIGHT_GREEN),
                Part(minus(oval(52f, 70f, 72f, 92f), shellAll), LIGHT_GREEN),
                Part(minus(circle(11f, 62f, 6f), shellAll), LIGHT_GREEN),
                Part(eye, DARK), Part(cheek, CHEEK)
            )
        )
    }

    private fun rabbit(): Drawing {
        val headAll = oval(14f, 40f, 86f, 94f)
        val f = face(50f, 64f, 12f, 24f, nose = true)
        val innerL = oval(32f, 14f, 44f, 42f)
        val innerR = oval(56f, 14f, 68f, 42f)
        val earL = minus(oval(26f, 4f, 50f, 52f), headAll, innerL)
        val earR = minus(oval(50f, 4f, 74f, 52f), headAll, innerR)
        val parts = mutableListOf(
            Part(minus(headAll, *f.holes), TAN),
            Part(earL, TAN), Part(earR, TAN),
            Part(minus(innerL, headAll), PINK), Part(minus(innerR, headAll), PINK)
        )
        parts.addAll(f.parts)
        return Drawing("Conejo", parts)
    }

    private fun ladybug(): Drawing {
        val bodyAll = circle(50f, 58f, 35f)
        val headAll = circle(50f, 24f, 15f)
        val eyes = listOf(circle(43f, 22f, 3f), circle(57f, 22f, 3f))
        val spots = listOf(
            circle(38f, 48f, 6f), circle(62f, 48f, 6f), circle(50f, 70f, 6f),
            circle(30f, 68f, 4f), circle(70f, 68f, 4f)
        )
        val parts = mutableListOf(
            Part(minus(bodyAll, headAll, *spots.toTypedArray()), RED),
            Part(minus(headAll, bodyAll, *eyes.toTypedArray()), DARK)
        )
        spots.forEach { parts.add(Part(it, DARK)) }
        eyes.forEach { parts.add(Part(it, YELLOW)) }
        return Drawing("Mariquita", parts)
    }

    private fun pig(): Drawing {
        val headAll = circle(50f, 56f, 34f)
        val snout = oval(34f, 54f, 66f, 76f)
        val nostrilL = circle(44.5f, 65f, 2.6f)
        val nostrilR = circle(55.5f, 65f, 2.6f)
        val eyeL = circle(35f, 46f, 4.2f)
        val eyeR = circle(65f, 46f, 4.2f)
        val cheekL = circle(25f, 58f, 4.5f)
        val cheekR = circle(75f, 58f, 4.5f)
        val earL = roundPoly(9f, 18f, 44f, 20f, 12f, 46f, 28f)
        val earR = roundPoly(9f, 82f, 44f, 80f, 12f, 54f, 28f)
        return Drawing(
            "Cerdito",
            listOf(
                Part(minus(headAll, eyeL, eyeR, cheekL, cheekR, snout), PIG),
                Part(minus(earL, headAll), PIG2),
                Part(minus(earR, headAll), PIG2),
                Part(minus(snout, nostrilL, nostrilR), PIG2),
                Part(nostrilL, DARK), Part(nostrilR, DARK),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun dog(): Drawing {
        val headAll = oval(18f, 34f, 82f, 88f)
        val muzzle = oval(34f, 58f, 66f, 82f)
        val nose = oval(43f, 59f, 57f, 68f)
        val mouth = smile(45f, 66f, 55f, 76f)
        val eyeL = circle(36f, 50f, 4.5f)
        val eyeR = circle(64f, 50f, 4.5f)
        val cheekL = circle(26f, 66f, 4.5f)
        val cheekR = circle(74f, 66f, 4.5f)
        val earL = oval(6f, 30f, 30f, 72f)
        val earR = oval(70f, 30f, 94f, 72f)
        return Drawing(
            "Perro",
            listOf(
                Part(minus(headAll, eyeL, eyeR, cheekL, cheekR, muzzle), GOLD),
                Part(minus(earL, headAll), BROWN),
                Part(minus(earR, headAll), BROWN),
                Part(minus(muzzle, nose, mouth), BEIGE),
                Part(nose, DARK), Part(mouth, MOUTH),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun bear(): Drawing {
        val headAll = circle(50f, 58f, 32f)
        val muzzle = circle(50f, 68f, 14f)
        val nose = oval(44f, 60f, 56f, 68f)
        val mouth = smile(46f, 68f, 54f, 76f)
        val eyeL = circle(36f, 50f, 4f)
        val eyeR = circle(64f, 50f, 4f)
        val cheekL = circle(25f, 64f, 4.5f)
        val cheekR = circle(75f, 64f, 4.5f)
        val earAllL = circle(24f, 28f, 13f)
        val earAllR = circle(76f, 28f, 13f)
        val innerL = circle(24f, 28f, 6.5f)
        val innerR = circle(76f, 28f, 6.5f)
        return Drawing(
            "Osito",
            listOf(
                Part(minus(headAll, eyeL, eyeR, cheekL, cheekR, muzzle), BROWN),
                Part(minus(earAllL, headAll, innerL), BROWN),
                Part(minus(earAllR, headAll, innerR), BROWN),
                Part(minus(innerL, headAll), PINK),
                Part(minus(innerR, headAll), PINK),
                Part(minus(muzzle, nose, mouth), BEIGE),
                Part(nose, DARK), Part(mouth, MOUTH),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun frog(): Drawing {
        val headAll = oval(12f, 42f, 88f, 92f)
        val bumpL = circle(30f, 40f, 14f)
        val bumpR = circle(70f, 40f, 14f)
        val whiteL = circle(30f, 39f, 9f)
        val whiteR = circle(70f, 39f, 9f)
        val pupilL = circle(30f, 40f, 4f)
        val pupilR = circle(70f, 40f, 4f)
        val mouth = smile(32f, 58f, 68f, 80f)
        val cheekL = circle(21f, 68f, 5f)
        val cheekR = circle(79f, 68f, 5f)
        val nostrilL = circle(46f, 54f, 1.8f)
        val nostrilR = circle(54f, 54f, 1.8f)
        return Drawing(
            "Rana",
            listOf(
                Part(minus(headAll, mouth, cheekL, cheekR, nostrilL, nostrilR), GREEN),
                Part(minus(bumpL, headAll, whiteL), GREEN),
                Part(minus(bumpR, headAll, whiteR), GREEN),
                Part(minus(whiteL, headAll, pupilL), EYEWHITE),
                Part(minus(whiteR, headAll, pupilR), EYEWHITE),
                Part(pupilL, DARK), Part(pupilR, DARK),
                Part(mouth, MOUTH),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK),
                Part(nostrilL, DARK), Part(nostrilR, DARK)
            )
        )
    }

    private fun penguin(): Drawing {
        val bodyAll = oval(22f, 14f, 78f, 94f)
        val patch = oval(30f, 24f, 70f, 54f)
        val belly = oval(34f, 56f, 66f, 90f)
        val beak = roundPoly(2f, 44f, 42f, 56f, 42f, 50f, 50f)
        val eyeL = circle(42f, 35f, 3.8f)
        val eyeR = circle(58f, 35f, 3.8f)
        val cheekL = circle(37f, 45f, 3.6f)
        val cheekR = circle(63f, 45f, 3.6f)
        return Drawing(
            "Pingüino",
            listOf(
                Part(minus(bodyAll, patch, belly), NAVY),
                Part(minus(oval(8f, 44f, 26f, 78f), bodyAll), NAVY),
                Part(minus(oval(74f, 44f, 92f, 78f), bodyAll), NAVY),
                Part(minus(patch, eyeL, eyeR, cheekL, cheekR, beak), BELLY),
                Part(belly, BELLY),
                Part(beak, ORANGE),
                Part(minus(oval(30f, 90f, 48f, 99f), bodyAll), ORANGE),
                Part(minus(oval(52f, 90f, 70f, 99f), bodyAll), ORANGE),
                Part(eyeL, DARK), Part(eyeR, DARK),
                Part(cheekL, CHEEK), Part(cheekR, CHEEK)
            )
        )
    }

    private fun whale(): Drawing {
        val bodyAll = oval(10f, 36f, 86f, 84f)
        val bellyZone = oval(0f, 58f, 100f, 130f)
        val bellyAll = intersect(bodyAll, bellyZone)
        val eye = circle(28f, 52f, 4.5f)
        val cheek = circle(24f, 69f, 4.2f)
        val mouth = smile(32f, 62f, 46f, 72f)
        val tail = minus(roundPoly(10f, 70f, 62f, 88f, 28f, 96f, 56f), bodyAll)
        val parts = mutableListOf(
            Part(minus(bodyAll, bellyZone, eye), BLUE),
            Part(minus(bellyAll, cheek, mouth), CREAM),
            Part(tail, BLUE),
            Part(eye, DARK), Part(cheek, CHEEK), Part(mouth, MOUTH)
        )
        listOf(
            circle(48f, 28f, 3f), circle(42f, 20f, 3f),
            circle(54f, 20f, 3f), circle(48f, 13f, 3f)
        ).forEach { parts.add(Part(it, SKY)) }
        return Drawing("Ballena", parts)
    }

    private fun butterfly(): Drawing {
        val upperLAll = circle(30f, 38f, 20f)
        val upperRAll = circle(70f, 38f, 20f)
        val lowerLAll = circle(35f, 70f, 15f)
        val lowerRAll = circle(65f, 70f, 15f)
        val bodyAll = union(oval(42f, 30f, 58f, 88f), circle(50f, 28f, 10f))
        val sUL = circle(24f, 34f, 7f)
        val sUR = circle(76f, 34f, 7f)
        val sLL = circle(33f, 70f, 5f)
        val sLR = circle(67f, 70f, 5f)
        val antL = minus(roundPoly(1.2f, 46f, 32f, 49f, 31f, 43f, 15f, 40f, 17f), bodyAll)
        val antR = minus(roundPoly(1.2f, 54f, 32f, 51f, 31f, 57f, 15f, 60f, 17f), bodyAll)
        return Drawing(
            "Mariposa",
            listOf(
                Part(minus(upperLAll, bodyAll, sUL), PURPLE),
                Part(minus(upperRAll, bodyAll, sUR), PURPLE),
                Part(minus(lowerLAll, bodyAll, upperLAll, sLL), CORAL),
                Part(minus(lowerRAll, bodyAll, upperRAll, sLR), CORAL),
                Part(sUL, YELLOW), Part(sUR, YELLOW),
                Part(sLL, PINK), Part(sLR, PINK),
                Part(bodyAll, DARK),
                Part(antL, DARK), Part(antR, DARK),
                Part(circle(41f, 15.5f, 3.5f), DARK), Part(circle(59f, 15.5f, 3.5f), DARK)
            )
        )
    }

    private fun bee(): Drawing {
        val bodyAll = circle(50f, 58f, 30f)
        val stripe1 = intersect(bodyAll, rect(0f, 70f, 100f, 77f))
        val stripe2 = intersect(bodyAll, rect(0f, 80f, 100f, 87f))
        val f = face(50f, 50f, 10f, 19f)
        val body = minus(bodyAll, *f.holes, stripe1, stripe2)
        val antL = minus(roundPoly(1.2f, 46f, 32f, 49f, 31f, 43f, 15f, 40f, 17f), bodyAll)
        val antR = minus(roundPoly(1.2f, 54f, 32f, 51f, 31f, 57f, 15f, 60f, 17f), bodyAll)
        val parts = mutableListOf(
            Part(body, YELLOW),
            Part(stripe1, DARK), Part(stripe2, DARK),
            Part(minus(oval(12f, 14f, 42f, 44f), bodyAll), SKY),
            Part(minus(oval(58f, 14f, 88f, 44f), bodyAll), SKY),
            Part(antL, DARK), Part(antR, DARK),
            Part(circle(41f, 15.5f, 3.5f), DARK), Part(circle(59f, 15.5f, 3.5f), DARK),
            Part(minus(roundPoly(2f, 45f, 86f, 55f, 86f, 50f, 97f), bodyAll), DARK)
        )
        parts.addAll(f.parts)
        return Drawing("Abeja", parts)
    }
}
