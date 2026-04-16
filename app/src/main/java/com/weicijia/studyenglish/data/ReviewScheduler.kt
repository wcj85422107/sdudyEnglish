package com.weicijia.studyenglish.data

import kotlin.math.max
import kotlin.math.min

object ReviewScheduler {
    fun dueAfterLearning(now: Long): Long = now + 12 * 60 * 60 * 1000L

    fun dueAfterRemember(now: Long, rememberCount: Int): Long {
        val nextCount = rememberCount + 1
        val nextDays = min(30, max(1, 1 shl min(4, nextCount)))
        return now + nextDays * 24 * 60 * 60 * 1000L
    }

    fun dueAfterForget(now: Long): Long = now + 6 * 60 * 60 * 1000L
}
