package com.venturelens.app

import kotlin.math.abs
import kotlin.math.roundToInt

data class BType(val n: String, val capex: Double, val sq: Double, val tk: Double, val cu: Double, val cogs: Double, val staff: Double, val inc: Double)
data class Area(val c: String, val n: String, val rent: Double, val foot: Double, val inc: Double, val comp: Double)
data class Adj(val cust: Double = 1.0, val tk: Double = 1.0, val rent: Double = 1.0)
data class Res(val rev: Double, val profit: Double, val startup: Double, val margin: Double, val fit: Double, val score: Int, val cum: List<Double>, val be: Double?)

private fun T(n: String, capex: Int, sq: Int, tk: Int, cu: Int, cogs: Double, staff: Int, inc: Int) =
    BType(n, capex.toDouble(), sq.toDouble(), tk.toDouble(), cu.toDouble(), cogs, staff.toDouble(), inc.toDouble())
private fun A(c: String, n: String, rent: Int, foot: Int, inc: Int, comp: Int) =
    Area(c, n, rent.toDouble(), foot.toDouble(), inc.toDouble(), comp.toDouble())

object VL {
    val types = linkedMapOf(
        "cafe" to T("Café", 3500000, 900, 850, 110, 0.34, 260000, 62),
        "gym" to T("Gym", 6000000, 2500, 3000, 45, 0.05, 300000, 68),
        "pharmacy" to T("Pharmacy", 4500000, 600, 1400, 90, 0.72, 150000, 52),
        "bakery" to T("Bakery", 2500000, 700, 650, 150, 0.45, 200000, 55),
        "salon" to T("Salon", 2800000, 800, 2800, 20, 0.15, 230000, 66),
        "tutoring" to T("Tutoring centre", 1500000, 1200, 6000, 12, 0.05, 220000, 58)
    )
    val areas = listOf(
        A("Islamabad", "F-7 Markaz", 260, 88, 85, 80), A("Islamabad", "F-10 Markaz", 200, 80, 80, 70),
        A("Islamabad", "G-11 Markaz", 130, 70, 62, 50), A("Islamabad", "I-8 Markaz", 150, 72, 60, 62),
        A("Islamabad", "Blue Area", 300, 90, 78, 85), A("Islamabad", "DHA Phase 2", 140, 60, 72, 40),
        A("Rawalpindi", "Saddar", 190, 92, 55, 88), A("Rawalpindi", "Satellite Town", 110, 75, 58, 65),
        A("Rawalpindi", "Commercial Market", 130, 78, 56, 70), A("Rawalpindi", "Bahria Town Ph 7", 120, 66, 74, 45),
        A("Rawalpindi", "Chaklala Scheme 3", 90, 62, 52, 40), A("Rawalpindi", "Gulraiz", 85, 58, 54, 35)
    )

    private fun clamp(x: Double) = maxOf(0.0, minOf(100.0, x))

    fun calc(a: Area, t: BType, j: Adj = Adj()): Res {
        val cust = t.cu * (0.45 + a.foot / 100.0 * 1.1) * (1.0 - a.comp / 100.0 * 0.45) * j.cust
        val ticket = t.tk * (0.8 + a.inc / 100.0 * 0.5) * j.tk
        val rev = cust * ticket * 28.0
        val rent = a.rent * t.sq * j.rent
        val cost = rev * t.cogs + t.staff + rent + rev * 0.04 + 60000.0
        val profit = rev - cost
        val startup = t.capex + rent * 3.0 + 400000.0
        val margin = if (rev != 0.0) profit / rev else -1.0
        val fit = clamp(100.0 - abs(a.inc - t.inc) * 1.2)
        val ps = clamp(50.0 + margin * 250.0)
        val score = (0.28 * a.foot + 0.22 * fit + 0.25 * (100.0 - a.comp) + 0.25 * ps).roundToInt()
        val cum = (0..12).map { -startup + profit * it }
        return Res(rev, profit, startup, margin, fit, score, cum, if (profit > 0) startup / profit else null)
    }

    fun swot(a: Area, r: Res): List<Pair<String, List<String>>> {
        val s = mutableListOf<String>(); val w = mutableListOf<String>()
        val o = mutableListOf<String>(); val t = mutableListOf<String>()
        if (a.foot >= 75) s.add("High foot traffic") else w.add("Moderate foot traffic")
        if (r.fit >= 75) s.add("Customer income matches this business") else w.add("Income level is a weak match")
        if (a.comp <= 50) o.add("Few direct competitors: room to lead the area") else t.add("Crowded area: expect price pressure")
        if (r.margin > 0.2) s.add("Healthy estimated margin") else w.add("Thin margin leaves little room for error")
        if (a.rent >= 200) t.add("High rent can erase profit if sales dip") else o.add("Manageable rent keeps break-even closer")
        return listOf("Strengths" to s, "Weaknesses" to w, "Opportunities" to o, "Threats" to t)
    }
}
