package com.example.prefixblocker

import android.telecom.Call
import android.telecom.CallScreeningService

class CallBlockService : CallScreeningService() {

    override fun onScreenCall(details: Call.Details) {
        // Chỉ xử lý cuộc gọi đến
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val number = details.handle?.schemeSpecificPart ?: ""
        val n = PrefixStore.normalize(number)
        val matched = if (n.isEmpty()) null
        else PrefixStore.getAll(this).firstOrNull { n.startsWith(it) }
        val block = matched != null

        if (block) {
            try { BlockLog.add(this, number, matched!!) } catch (_: Exception) {}
        }

        val response = CallResponse.Builder()
            .setDisallowCall(block)        // không cho đổ chuông
            .setRejectCall(block)          // từ chối cuộc gọi
            .setSkipCallLog(block)         // không ghi vào nhật ký cuộc gọi
            .setSkipNotification(block)    // không hiện thông báo cuộc gọi nhỡ
            .build()

        respondToCall(details, response)
    }
}
