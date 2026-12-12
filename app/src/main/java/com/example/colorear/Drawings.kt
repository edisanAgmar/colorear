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
            fish(), cat(), chick(), turtle(), rabbit(), ladybug()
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
            val r = if (i % 2 == 0) 44f else 22f
            pts[2 * i] = 50f + r * cos(a).toFloat()
            pts[2 * i + 1] = 54f + r * sin(a).toFloat()
        }
        val f = face(50f, 50f, 8f, 15f)
        val parts = mutableListOf(Part(minus(roundPoly(6f, *pts), *f.holes), YELLOW))
        parts.addAll(f.parts)
        return Drawing("Estrella", parts)
    }

    private fun house(): Drawing {
        val roof = roundPoly(5f, 12f, 52f, 50f, 16f, 88f, 52f)
        val door = union(rect(44f, 72f, 58f, 90f), circle(51f, 72f, 7f))
        val winL = roundPoly(3f, 26f, 58f, 40f, 58f, 40f, 72f, 26f, 72f)
        val winR = roundPoly(3f, 60f, 58f, 74f, 58f, 72f, 74f, 72f, 60f, 72f)
        val wallAll = roundPoly(3f, 20f, 50f, 80f, 50f, 80f, 90f, 20f, 90f)
        val wall = minus(wallAll, roof, door, winL, winR)
        val chimney = minus(roundPoly(2f, 66f, 24f, 76f, 24f, 76f, 44f, 66f, 44f), roof)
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
                2.5f,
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
        val trunkAll = roundPoly(3f, 43f, 56f, 57f, 56f, 61f, 92f, 39f, 92f)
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
        val tail = minus(roundPoly(6f, 70f, 52f, 94f, 30f, 94f, 74f), bodyAll)
        val fin = minus(roundPoly(4f, 34f, 38f, 48f, 18f, 62f, 38f), bodyAll)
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

        val outerL = roundPoly(5f, 20f, 50f, 22f, 10f, 48f, 34f)
        val innerL = roundPoly(3f, 26f, 44f, 27f, 20f, 41f, 34f)
        val outerR = roundPoly(5f, 80f, 50f, 78f, 10f, 52f, 34f)
        val innerR = roundPoly(3f, 74f, 44f, 73f, 20f, 59f, 34f)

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
        val shellAll = oval(16f, 30f, 76f, 80f)
        val hex = roundPoly(3f, 46f, 40f, 58f, 47f, 58f, 61f, 46f, 68f, 34f, 61f, 34f, 47f)
        val headAll = circle(85f, 58f, 11f)
        val eye = circle(88f, 54f, 2.6f)
        val cheek = circle(89f, 63f, 3f)
        val head = minus(headAll, shellAll, eye, cheek)
        return Drawing(
            "Tortuga",
            listOf(
                Part(minus(shellAll, hex), GREEN),
                Part(hex, BROWN),
                Part(head, LIGHT_GREEN),
                Part(minus(oval(24f, 68f, 40f, 88f), shellAll), LIGHT_GREEN),
                Part(minus(oval(52f, 68f, 68f, 88f), shellAll), LIGHT_GREEN),
                Part(minus(roundPoly(2f, 18f, 52f, 4f, 58f, 18f, 64f), shellAll), LIGHT_GREEN),
                Part(eye, DARK), Part(cheek, CHEEK)
            )
        )
    }

    private fun rabbit(): Drawing {
        val headAll = circle(50f, 66f, 27f)
        val f = face(50f, 62f, 11f, 20f, nose = true)
        val innerL = oval(34f, 12f, 42f, 40f)
        val innerR = oval(58f, 12f, 66f, 40f)
        val earL = minus(oval(30f, 2f, 46f, 46f), headAll, innerL)
        val earR = minus(oval(54f, 2f, 70f, 46f), headAll, innerR)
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
}
