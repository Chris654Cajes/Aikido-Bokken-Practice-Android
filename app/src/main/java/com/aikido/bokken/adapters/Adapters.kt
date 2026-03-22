package com.aikido.bokken.adapters

import android.content.res.ColorStateList
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aikido.bokken.R
import com.aikido.bokken.data.database.PracticeSession
import com.aikido.bokken.data.database.TechniqueBreakdown
import com.aikido.bokken.data.models.Technique
import com.aikido.bokken.data.models.TechniqueCategory
import com.aikido.bokken.data.models.TechniqueRepository
import java.text.SimpleDateFormat
import java.util.*

class CategoryAdapter(
    private val categories: List<TechniqueCategory>,
    private val onTechniqueClick: (Technique) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.VH>() {
    private val expanded = mutableSetOf(TechniqueCategory.SUBURI)
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val header:  LinearLayout = view.findViewById(R.id.categoryHeader)
        val icon:    TextView     = view.findViewById(R.id.tvCategoryIcon)
        val name:    TextView     = view.findViewById(R.id.tvCategoryName)
        val count:   TextView     = view.findViewById(R.id.tvTechniqueCount)
        val arrow:   ImageView    = view.findViewById(R.id.ivExpand)
        val innerRv: RecyclerView = view.findViewById(R.id.rvTechniquesInCategory)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_technique_category, parent, false))
    override fun getItemCount() = categories.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        val cat = categories[pos]
        val techniques = TechniqueRepository.getByCategory(cat)
        h.icon.text  = cat.icon
        h.name.text  = cat.displayName
        h.count.text = "${techniques.size} techniques"
        val isExpanded = expanded.contains(cat)
        h.innerRv.visibility = if (isExpanded) View.VISIBLE else View.GONE
        h.arrow.rotation     = if (isExpanded) 180f else 0f
        h.innerRv.layoutManager = LinearLayoutManager(h.itemView.context)
        h.innerRv.adapter = TechniqueRowAdapter(techniques, onTechniqueClick)
        h.header.setOnClickListener {
            if (expanded.contains(cat)) expanded.remove(cat) else expanded.add(cat)
            notifyItemChanged(pos)
        }
    }
}

class TechniqueRowAdapter(
    private val techniques: List<Technique>,
    private val onClick: (Technique) -> Unit
) : RecyclerView.Adapter<TechniqueRowAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val number:   TextView     = view.findViewById(R.id.tvNumber)
        val name:     TextView     = view.findViewById(R.id.tvTechniqueName)
        val japanese: TextView     = view.findViewById(R.id.tvJapaneseName)
        val dots:     LinearLayout = view.findViewById(R.id.difficultyDots)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_technique_row, parent, false))
    override fun getItemCount() = techniques.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        val t = techniques[pos]
        h.number.text   = if (t.number > 0) "${t.number}" else "★"
        h.name.text     = t.name
        h.japanese.text = t.japaneseName
        h.dots.removeAllViews()
        val dp6 = (6 * h.itemView.context.resources.displayMetrics.density).toInt()
        repeat(5) { i ->
            val dot = View(h.itemView.context)
            dot.layoutParams = LinearLayout.LayoutParams(dp6, dp6).apply { setMargins(3,0,3,0) }
            dot.setBackgroundResource(R.drawable.bg_circle_indigo)
            dot.alpha = if (i < t.difficulty) 1f else 0.2f
            h.dots.addView(dot)
        }
        h.itemView.setOnClickListener { onClick(t) }
    }
}

class SessionAdapter(private var sessions: List<PracticeSession> = emptyList()) :
    RecyclerView.Adapter<SessionAdapter.VH>() {
    private val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val technique:  TextView    = view.findViewById(R.id.tvSessionTechnique)
        val date:       TextView    = view.findViewById(R.id.tvSessionDate)
        val confidence: TextView    = view.findViewById(R.id.tvSessionConfidence)
        val statusIcon: FrameLayout = view.findViewById(R.id.statusIcon)
        val ivStatus:   ImageView   = view.findViewById(R.id.ivStatus)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_session_card, parent, false))
    override fun getItemCount() = sessions.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        val s = sessions[pos]
        h.technique.text  = s.techniqueName
        h.date.text       = fmt.format(Date(s.timestamp))
        h.confidence.text = "${(s.confidenceScore * 100).toInt()}%"
        val green = 0xFF00E676.toInt(); val red = 0xFFFF1744.toInt()
        h.confidence.setTextColor(if (s.isCorrect) green else 0xFF888888.toInt())
        h.ivStatus.setColorFilter(if (s.isCorrect) green else red)
        h.statusIcon.backgroundTintList = ColorStateList.valueOf(if (s.isCorrect) 0x2200E676.toInt() else 0x22FF1744.toInt())
    }
    fun submitList(list: List<PracticeSession>) { sessions = list; notifyDataSetChanged() }
}

class BreakdownAdapter(private var items: List<TechniqueBreakdown> = emptyList()) :
    RecyclerView.Adapter<BreakdownAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name:     TextView    = view.findViewById(R.id.tvBreakdownName)
        val score:    TextView    = view.findViewById(R.id.tvBreakdownScore)
        val progress: ProgressBar = view.findViewById(R.id.progressBreakdown)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_breakdown_row, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = items[pos]
        val pct  = if (item.totalAttempts > 0) item.correctCount * 100 / item.totalAttempts else 0
        h.name.text         = item.techniqueName
        h.score.text        = "${item.correctCount}/${item.totalAttempts}"
        h.progress.progress = pct
    }
    fun submitList(list: List<TechniqueBreakdown>) { items = list; notifyDataSetChanged() }
}

class KeyPointsAdapter(private val points: List<String>) :
    RecyclerView.Adapter<KeyPointsAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.tvPointNumber)
        val text:   TextView = view.findViewById(R.id.tvPointText)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_key_point, parent, false))
    override fun getItemCount() = points.size
    override fun onBindViewHolder(h: VH, pos: Int) {
        h.number.text = "${pos + 1}."
        h.text.text   = points[pos]
    }
}
