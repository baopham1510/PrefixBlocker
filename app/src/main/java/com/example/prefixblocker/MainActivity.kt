package com.example.prefixblocker

import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val REQ_ROLE = 1001
    private lateinit var status: TextView
    private lateinit var enableBtn: Button
    private lateinit var prefixAdapter: ArrayAdapter<String>
    private lateinit var historyAdapter: ArrayAdapter<String>
    private lateinit var historyCount: TextView
    private lateinit var prefixPanel: LinearLayout
    private lateinit var historyPanel: LinearLayout
    private lateinit var tabPrefix: Button
    private lateinit var tabHistory: Button

    private val fmt = SimpleDateFormat("HH:mm:ss  dd/MM/yyyy", Locale("vi", "VN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "Chặn đầu số điện thoại"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
        })

        status = TextView(this).apply { setPadding(0, pad / 2, 0, pad / 2) }
        root.addView(status)

        enableBtn = Button(this).apply {
            text = "Bật chức năng chặn"
            setOnClickListener { requestRole() }
        }
        root.addView(enableBtn)

        // Hai tab
        tabPrefix = Button(this).apply { text = "Đầu số" }
        tabHistory = Button(this).apply { text = "Lịch sử chặn" }
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(tabPrefix, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(tabHistory, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(tabs)

        // ----- Panel đầu số -----
        prefixPanel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val input = EditText(this).apply {
            hint = "Nhập đầu số, vd: 02899"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val addBtn = Button(this).apply { text = "Thêm" }
        prefixPanel.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(addBtn)
        })
        prefixPanel.addView(TextView(this).apply {
            text = "Chạm vào một đầu số để xoá:"
            setPadding(0, pad / 2, 0, pad / 2)
        })
        prefixAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        val prefixList = ListView(this).apply { adapter = prefixAdapter }
        prefixPanel.addView(prefixList, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(prefixPanel, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        // ----- Panel lịch sử -----
        historyPanel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        historyCount = TextView(this).apply { setTypeface(null, Typeface.BOLD) }
        val clearBtn = Button(this).apply { text = "Xoá lịch sử" }
        historyPanel.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, pad / 2, 0, pad / 2)
            addView(historyCount, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(clearBtn)
        })
        historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        val historyList = ListView(this).apply { adapter = historyAdapter }
        historyPanel.addView(historyList, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(historyPanel, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)

        tabPrefix.setOnClickListener { showTab(false) }
        tabHistory.setOnClickListener { showTab(true) }

        addBtn.setOnClickListener {
            if (PrefixStore.add(this, input.text.toString())) {
                input.setText("")
                refresh()
            } else {
                Toast.makeText(this, "Đầu số phải có ít nhất 3 chữ số", Toast.LENGTH_SHORT).show()
            }
        }
        prefixList.setOnItemClickListener { _, _, pos, _ ->
            PrefixStore.remove(this, prefixAdapter.getItem(pos)!!)
            refresh()
        }
        clearBtn.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage("Xoá toàn bộ lịch sử chặn?")
                .setPositiveButton("Xoá") { _, _ -> BlockLog.clear(this); refresh() }
                .setNegativeButton("Huỷ", null)
                .show()
        }

        showTab(false)
    }

    private fun showTab(history: Boolean) {
        historyPanel.visibility = if (history) View.VISIBLE else View.GONE
        prefixPanel.visibility = if (history) View.GONE else View.VISIBLE
        tabHistory.isEnabled = !history
        tabPrefix.isEnabled = history
        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun hasRole(): Boolean {
        val rm = getSystemService(Context.ROLE_SERVICE) as RoleManager
        return rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    private fun requestRole() {
        val rm = getSystemService(Context.ROLE_SERVICE) as RoleManager
        if (rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            startActivityForResult(
                rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), REQ_ROLE)
        } else {
            Toast.makeText(this, "Máy không hỗ trợ chức năng này", Toast.LENGTH_LONG).show()
        }
    }

    private fun refresh() {
        val ok = hasRole()
        status.text = if (ok) "✅ Đang hoạt động" else "⚠️ Chưa bật: cần đặt app làm ứng dụng chặn cuộc gọi/ID người gọi"
        enableBtn.visibility = if (ok) View.GONE else View.VISIBLE

        prefixAdapter.clear()
        prefixAdapter.addAll(PrefixStore.getAll(this))
        prefixAdapter.notifyDataSetChanged()

        val log = BlockLog.getAll(this)
        historyCount.text = "Đã chặn: ${log.size} cuộc gọi"
        historyAdapter.clear()
        historyAdapter.addAll(log.map {
            "${it.number.ifEmpty { "(không rõ số)" }}\n${fmt.format(Date(it.time))}  •  đầu số ${it.prefix}"
        })
        historyAdapter.notifyDataSetChanged()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        refresh()
    }
}
