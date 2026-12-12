package com.example.colorear

import android.graphics.Color
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/** Una parte del dibujo: su forma y el color con el que se pinta. */
class Part(val path: Path, val color: Int)

class Drawing(val name: String, val parts: List<Part>)

/** Todos los dibujos están definidos en un lienzo de 100 x 100. */
object Drawings {

    private val RED = Color.rgb(229, 57, 53)
    private val GREEN = Color.rgb(67, 160, 71)
    private val YELLOW = Color.rgb(255, 214, 0)
    private val BROWN = Color.rgb(121, 85, 72)
    private val BLUE = Color.rgb(100, 181, 246)
    private val ORANGE = Color.rgb(251, 140, 0)
    private val BEIGE = Color.rgb(255, 224, 130)
    private val PINK = Color.rgb(240, 98, 146)
    private val LIGHT_GREEN = Color.rgb(165, 214, 167)
    private val DARK = Color.rgb(66, 66, 66)
    private val GRAY = Color.rgb(176, 176, 176)

    private fun circle(cx: Float, cy: Float, r: Float) =
        Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }

    private fun oval(l: Float, t: Float, r: Float, b: Float) =
        Path().apply { addOval(RectF(l, t, r, b), Path.Direction.CW) }

    private fun rect(l: Float, t: Float, r: Float, b: Float) =
        Path().apply { addRect(l, t, r, b, Path.Direction.CW) }

    private fun poly(vararg p: Float) = Path().apply {
        moveTo(p[0], p[1])
        var i = 2
        while (i < p.size) { lineTo(p[i], p[i + 1]); i += 2 }
        close()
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

    val all: List<Drawing> by lazy { listOf(
        flower(), star(), house(), sun(), tree(),
        fish(), cat(), chick(), turtle(), rabbit(), ladybug()
    ) }

    private fun flower(): Drawing {
        val circles = (0 until 5).map { i ->
            val a = Math.toRadians(-90.0 + 72.0 * i)
            circle(50f + 17f * cos(a).toFloat(), 35f + 17f * sin(a).toFloat(), 13f)
        }
        val petalsAll = union(*circles.toTypedArray())
        val center = circle(50f, 35f, 10f)
        val petals = minus(petalsAll, center)
        val stemRect = rect(47f, 40f, 53f, 92f)
        val stem = minus(stemRect, petalsAll, center)
        val leafL = minus(oval(26f, 68f, 49f, 79f), stemRect)
        val leafR = minus(oval(51f, 74f, 74f, 85f), stemRect)
        return Drawing(
            "Flor",
            listOf(
                Part(petals, RED),
                Part(center, YELLOW),
                Part(stem, GREEN),
                Part(leafL, GREEN),
                Part(leafR, GREEN)
            )
        )
    }

    private fun house(): Drawing {
        val door = rect(44f, 64f, 58f, 90f)
        val winL = rect(26f, 58f, 38f, 70f)
        val winR = rect(62f, 58f, 74f, 70f)
        val wall = minus(rect(20f, 50f, 80f, 90f), door, winL, winR)
        val roof = poly(15f, 50f, 50f, 18f, 85f, 50f)
        return Drawing(
            "Casa",
            listOf(
                Part(wall, BEIGE),
                Part(roof, RED),
                Part(door, BROWN),
                Part(winL, BLUE),
                Part(winR, BLUE)
            )
        )
    }

    private fun sun(): Drawing {
        val disc = circle(50f, 50f, 20f)
        val parts = mutableListOf(Part(disc, YELLOW))
        for (i in 0 until 8) {
            val a = Math.toRadians(45.0 * i)
            val ca = cos(a).toFloat()
            val sa = sin(a).toFloat()
            val bx = 50f + ca * 18f
            val by = 50f + sa * 18f
            val w = 6f
            val ray = poly(
                bx - sa * w, by + ca * w,
                50f + ca * 44f, 50f + sa * 44f,
                bx + sa * w, by - ca * w
            )
            parts.add(Part(minus(ray, disc), ORANGE))
        }
        return Drawing("Sol", parts)
    }

    private fun tree(): Drawing {
        val trunkRect = rect(43f, 60f, 57f, 92f)
        val apples = listOf(circle(42f, 33f, 4f), circle(58f, 40f, 4f), circle(48f, 50f, 4f))
        val crownAll = union(circle(50f, 35f, 18f), circle(35f, 48f, 15f), circle(65f, 48f, 15f))
        val crown = minus(crownAll, trunkRect, *apples.toTypedArray())
        val trunk = minus(trunkRect, crownAll)
        val parts = mutableListOf(Part(crown, GREEN), Part(trunk, BROWN))
        apples.forEach { parts.add(Part(it, RED)) }
        return Drawing("Árbol", parts)
    }

    private fun fish(): Drawing {
        val bodyAll = oval(15f, 35f, 75f, 65f)
        val eye = circle(30f, 46f, 4f)
        val body = minus(bodyAll, eye)
        val tail = minus(poly(70f, 50f, 92f, 32f, 92f, 68f), bodyAll)
        val fin = minus(poly(38f, 38f, 50f, 22f, 58f, 37f), bodyAll)
        return Drawing(
            "Pez",
            listOf(
                Part(body, ORANGE),
                Part(tail, RED),
                Part(fin, RED),
                Part(eye, BLUE)
            )
        )
    }

    private fun star(): Drawing {
        val pts = FloatArray(20)
        for (i in 0 until 10) {
            val a = Math.toRadians(-90.0 + 36.0 * i)
            val r = if (i % 2 == 0) 44f else 18f
            pts[2 * i] = 50f + r * cos(a).toFloat()
            pts[2 * i + 1] = 54f + r * sin(a).toFloat()
        }
        return Drawing("Estrella", listOf(Part(poly(*pts), YELLOW)))
    }

    private fun cat(): Drawing {
        val headAll = circle(50f, 58f, 30f)
        val eyeL = circle(39f, 54f, 5f)
        val eyeR = circle(61f, 54f, 5f)
        val nose = poly(46f, 64f, 54f, 64f, 50f, 69f)
        val head = minus(headAll, eyeL, eyeR, nose)
        val earL = minus(poly(22f, 42f, 25f, 12f, 46f, 31f), headAll)
        val earR = minus(poly(78f, 42f, 75f, 12f, 54f, 31f), headAll)
        return Drawing(
            "Gato",
            listOf(
                Part(head, ORANGE), Part(earL, ORANGE), Part(earR, ORANGE),
                Part(eyeL, GREEN), Part(eyeR, GREEN), Part(nose, PINK)
            )
        )
    }

    private fun chick(): Drawing {
        val bodyAll = circle(50f, 63f, 27f)
        val headAll = circle(50f, 30f, 17f)
        val beak = poly(44f, 32f, 56f, 32f, 50f, 40f)
        val eye = circle(43f, 26f, 3f)
        val wing = oval(58f, 54f, 76f, 74f)
        val head = minus(headAll, beak, eye)
        val body = minus(bodyAll, headAll, wing)
        val wingP = minus(wing, headAll)
        val footL = rect(38f, 90f, 44f, 96f)
        val footR = rect(56f, 90f, 62f, 96f)
        return Drawing(
            "Pollito",
            listOf(
                Part(body, YELLOW), Part(head, YELLOW), Part(wingP, ORANGE),
                Part(beak, ORANGE), Part(eye, BROWN),
                Part(footL, ORANGE), Part(footR, ORANGE)
            )
        )
    }

    private fun turtle(): Drawing {
        val shellAll = oval(20f, 32f, 78f, 76f)
        val pattern = poly(49f, 44f, 61f, 51f, 61f, 63f, 49f, 70f, 37f, 63f, 37f, 51f)
        val shell = minus(shellAll, pattern)
        val head = minus(circle(86f, 56f, 9f), shellAll)
        val eye = circle(89f, 53f, 2f)
        val legL = minus(oval(28f, 66f, 42f, 86f), shellAll)
        val legR = minus(oval(58f, 66f, 72f, 86f), shellAll)
        val tail = minus(poly(22f, 54f, 8f, 58f, 22f, 62f), shellAll)
        return Drawing(
            "Tortuga",
            listOf(
                Part(shell, GREEN), Part(pattern, BROWN),
                Part(head, LIGHT_GREEN), Part(legL, LIGHT_GREEN),
                Part(legR, LIGHT_GREEN), Part(tail, LIGHT_GREEN)
            )
        )
    }

    private fun rabbit(): Drawing {
        val headAll = circle(50f, 64f, 26f)
        val innerL = oval(37f, 12f, 43f, 38f)
        val innerR = oval(57f, 12f, 63f, 38f)
        val earL = minus(oval(33f, 4f, 47f, 46f), headAll, innerL)
        val earR = minus(oval(53f, 4f, 67f, 46f), headAll, innerR)
        val eyeL = circle(40f, 60f, 3.5f)
        val eyeR = circle(60f, 60f, 3.5f)
        val nose = circle(50f, 69f, 4f)
        val head = minus(headAll, eyeL, eyeR, nose)
        return Drawing(
            "Conejo",
            listOf(
                Part(head, GRAY), Part(earL, GRAY), Part(earR, GRAY),
                Part(minus(innerL, headAll), PINK), Part(minus(innerR, headAll), PINK),
                Part(eyeL, BROWN), Part(eyeR, BROWN), Part(nose, PINK)
            )
        )
    }

    private fun ladybug(): Drawing {
        val bodyAll = circle(50f, 56f, 34f)
        val headAll = circle(50f, 20f, 14f)
        val spots = listOf(
            circle(38f, 46f, 6f), circle(62f, 46f, 6f), circle(50f, 68f, 6f),
            circle(33f, 66f, 4f), circle(67f, 66f, 4f)
        )
        val body = minus(bodyAll, headAll, *spots.toTypedArray())
        val head = minus(headAll, bodyAll)
        val parts = mutableListOf(Part(body, RED), Part(head, DARK))
        spots.forEach { parts.add(Part(it, DARK)) }
        return Drawing("Mariquita", parts)
    }
}
