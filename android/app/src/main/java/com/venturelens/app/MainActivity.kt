package com.venturelens.app

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.roundToInt

private val GREEN = Color.parseColor("#0B7A63")
private val INK = Color.parseColor("#12242B")
private val MUT = Color.parseColor("#5B6B70")
private val LINE = Color.parseColor("#D5DEDD")
private val BG = Color.parseColor("#EEF2F1")
private val BAD = Color.parseColor("#B4410F")
private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT

class ChartView(c: Context, private val cum: List<Double>) : View(c) {
    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val mn = cum.minOrNull() ?: 0.0
        val mx = maxOf(0.0, cum.maxOrNull() ?: 0.0)
        val span = if (mx - mn == 0.0) 1.0 else mx - mn
        fun y(v: Double) = (8.0 + (mx - v) / span * (h - 16f)).toFloat()
        fun x(i: Int) = 10f + i * (w - 20f) / 12f
        val zero = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = MUT; strokeWidth = 2f; pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f) }
        cv.drawLine(10f, y(0.0), w - 10f, y(0.0), zero)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GREEN; strokeWidth = 7f; style = Paint.Style.STROKE }
        for (i in 1 until cum.size) cv.drawLine(x(i - 1), y(cum[i - 1]), x(i), y(cum[i]), p)
    }
}

class MainActivity : Activity() {
    private var tab = 0
    private var ty = "cafe"
    private var city = "Islamabad"
    private var areaName: String? = null
    private var budget = 8000000.0
    private var j = Adj()
    private lateinit var content: LinearLayout
    private lateinit var navBtns: List<Button>

    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()
    private fun fmt(n: Double): String {
        val a = abs(n)
        val s = if (a >= 1e6) "%.2fM".format(a / 1e6) else "${(a / 1e3).roundToInt()}K"
        return (if (n < 0) "-" else "") + "PKR " + s
    }

    private fun tv(s: String, sp: Float = 15f, bold: Boolean = false, col: Int = INK) = TextView(this).apply {
        text = s; textSize = sp; setTextColor(col)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun btn(label: String, on: Boolean, f: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false
        setTextColor(if (on) Color.WHITE else INK)
        background = GradientDrawable().apply { cornerRadius = dp(22).toFloat(); setColor(if (on) GREEN else Color.WHITE); setStroke(dp(1), LINE) }
        setPadding(dp(14), 0, dp(14), 0)
        layoutParams = LinearLayout.LayoutParams(WRAP, dp(44)).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
        setOnClickListener { f() }
    }

    private fun chips(labels: List<String>, sel: Int, f: (Int) -> Unit): View {
        val row = LinearLayout(this)
        labels.forEachIndexed { i, l -> row.addView(btn(l, i == sel) { f(i) }) }
        return HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(row) }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply { cornerRadius = dp(14).toFloat(); setColor(Color.WHITE); setStroke(dp(1), LINE) }
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply { setMargins(0, dp(8), 0, dp(8)) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(BG) }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(24), dp(16), dp(16)) }
        root.addView(ScrollView(this).apply { addView(content) }, LinearLayout.LayoutParams(MATCH, 0, 1f))
        val nav = LinearLayout(this).apply { setBackgroundColor(Color.WHITE) }
        navBtns = listOf("Analyze", "Results", "Plan").mapIndexed { i, l ->
            Button(this).apply {
                text = l; isAllCaps = false; textSize = 15f
                background = null
                setOnClickListener { tab = i; draw() }
            }.also { nav.addView(it, LinearLayout.LayoutParams(0, dp(56), 1f)) }
        }
        root.addView(nav, LinearLayout.LayoutParams(MATCH, WRAP))
        setContentView(root)
        draw()
    }

    private fun draw() {
        navBtns.forEachIndexed { i, b ->
            b.setTextColor(if (i == tab) GREEN else MUT)
            b.setTypeface(null, if (i == tab) Typeface.BOLD else Typeface.NORMAL)
        }
        content.removeAllViews()
        val t = VL.types[ty]!!
        val list = VL.areas.filter { it.c == city }.map { it to VL.calc(it, t, j) }.sortedByDescending { it.second.score }
        val cur = list.firstOrNull { it.first.n == areaName } ?: list[0]
        areaName = cur.first.n
        val a = cur.first; val r = cur.second
        when (tab) {
            0 -> {
                content.addView(tv("VentureLens AI", 28f, true))
                content.addView(tv("Find the best neighbourhood for your business.", 14f, false, MUT))
                content.addView(tv("Business", 17f, true))
                val keys = VL.types.keys.toList()
                content.addView(chips(keys.map { VL.types[it]!!.n }, keys.indexOf(ty)) { ty = keys[it]; draw() })
                content.addView(tv("City", 17f, true))
                val cities = listOf("Islamabad", "Rawalpindi")
                content.addView(chips(cities, cities.indexOf(city)) { city = cities[it]; areaName = null; draw() })
                content.addView(tv("Budget", 17f, true))
                val bs = listOf(4e6, 8e6, 12e6, 20e6)
                content.addView(chips(bs.map { fmt(it) }, bs.indexOf(budget)) { budget = bs[it]; draw() })
                content.addView(tv("Best areas for ${t.n.lowercase()}", 17f, true))
                list.forEach { (q, z) ->
                    content.addView(Button(this).apply {
                        text = "${q.n}   ${z.score}/100"; isAllCaps = false; gravity = Gravity.START or Gravity.CENTER_VERTICAL
                        setTextColor(INK); textSize = 16f
                        background = GradientDrawable().apply { cornerRadius = dp(12).toFloat(); setColor(Color.WHITE); setStroke(dp(1), LINE) }
                        setOnClickListener { areaName = q.n; tab = 1; draw() }
                    }, LinearLayout.LayoutParams(MATCH, dp(56)).apply { setMargins(0, dp(4), 0, dp(4)) })
                }
                content.addView(tv("Illustrative seed data, not measured market data.", 12f, false, MUT))
            }
            1 -> {
                content.addView(tv(a.n, 26f, true))
                content.addView(tv("${t.n}, ${a.c}", 14f, false, MUT))
                val c1 = card()
                c1.addView(tv("${r.score}", 56f, true, GREEN))
                c1.addView(tv("Opportunity score out of 100", 14f, false, MUT))
                val over = r.startup > budget
                c1.addView(tv(if (over) "Over budget by ${fmt(r.startup - budget)}" else "Fits your budget", 15f, true, if (over) BAD else GREEN))
                content.addView(c1)
                val c2 = card()
                c2.addView(tv("Startup cost: ${fmt(r.startup)}", 16f, true))
                c2.addView(tv("Revenue per month: ${fmt(r.rev)}"))
                c2.addView(tv("Profit per month: ${fmt(r.profit)}", 15f, true, if (r.profit < 0) BAD else INK))
                c2.addView(tv("Break-even: " + (r.be?.let { "%.1f months".format(it) } ?: "No payback")))
                c2.addView(ChartView(this, r.cum), LinearLayout.LayoutParams(MATCH, dp(170)))
                c2.addView(tv("Cumulative cash, months 0 to 12", 12f, false, MUT))
                content.addView(c2)
                val c3 = card()
                c3.addView(tv("What if...", 17f, true))
                fun step(label: String, v: Double, set: (Double) -> Unit) {
                    val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
                    row.addView(tv("$label: ${(v * 100).roundToInt()}%"), LinearLayout.LayoutParams(0, WRAP, 1f))
                    row.addView(btn("-", false) { set(maxOf(0.6, (v - 0.1 + 1e-9).let { Math.round(it * 100) / 100.0 })); draw() })
                    row.addView(btn("+", false) { set(minOf(1.4, (v + 0.1).let { Math.round(it * 100) / 100.0 })); draw() })
                    c3.addView(row)
                }
                step("Customers", j.cust) { j = j.copy(cust = it) }
                step("Price", j.tk) { j = j.copy(tk = it) }
                step("Rent", j.rent) { j = j.copy(rent = it) }
                content.addView(c3)
            }
            else -> {
                content.addView(tv("Plan for ${a.n}", 26f, true))
                content.addView(tv("${t.n}, score ${r.score}/100", 14f, false, MUT))
                val c1 = card()
                VL.swot(a, r).forEach { (k, v) ->
                    c1.addView(tv(k, 16f, true))
                    c1.addView(tv(if (v.isEmpty()) "None flagged" else v.joinToString("\n") { "• $it" }))
                }
                content.addView(c1)
                val c2 = card()
                c2.addView(tv("Days 1 to 30", 16f, true))
                c2.addView(tv("Visit ${a.n} at three different hours and count customers. Confirm rent and sign the lease."))
                c2.addView(tv("Days 31 to 60", 16f, true))
                c2.addView(tv("Fit out, hire staff, register the business and set prices."))
                c2.addView(tv("Days 61 to 90", 16f, true))
                c2.addView(tv("Soft launch and collect feedback. Compare real sales with the estimated ${fmt(r.rev)} per month."))
                content.addView(c2)
            }
        }
    }
}
