package com.example.prefixblocker

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val REQ_ROLE = 1001
    private lateinit var status: TextView
    private lateinit var enableBtn: Button
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>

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

        val input = EditText(this).apply {
            hint = "Nhập đầu số, vd: 02899"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val addBtn = Button(this).apply { text = "Thêm" }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(addBtn)
        }
        root.addView(row)

        root.addView(TextView(this).apply {
            text = "Chạm vào một đầu số để xoá:"
            setPadding(0, pad, 0, pad / 2)
        })

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        listView = ListView(this).apply { this.adapter = this@MainActivity.adapter }
        root.addView(listView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)

        addBtn.setOnClickListener {
            if (PrefixStore.add(this, input.text.toString())) {
                input.setText("")
                refresh()
            } else {
                Toast.makeText(this, "Đầu số phải có ít nhất 3 chữ số", Toast.LENGTH_SHORT).show()
            }
        }
        listView.setOnItemClickListener { _, _, pos, _ ->
            PrefixStore.remove(this, adapter.getItem(pos)!!)
            refresh()
        }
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
        enableBtn.isEnabled = !ok
        adapter.clear()
        adapter.addAll(PrefixStore.getAll(this))
        adapter.notifyDataSetChanged()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        refresh()
    }
}
