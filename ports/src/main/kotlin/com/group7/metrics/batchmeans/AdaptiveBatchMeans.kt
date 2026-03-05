package com.group7.metrics.batchmeans

abstract class AdaptiveBatchMeans(val targetBatches: Int) {
    private val batchMeans: MutableList<Double> = ArrayList(targetBatches * 2)
    
    protected fun addBatchAndCollapse(x: Double): Boolean {
        batchMeans.add(x)
        return collapseBatchesIfNeeded()
    }

    fun batchCount() = batchMeans.size

    fun mean() = batchMeans.average()

    fun batchVariance(): Double {
        val b = batchMeans.size
        require(b >= 2)
        val mean = batchMeans.average()
        return batchMeans.sumOf { (it - mean) * (it - mean) } / (b - 1)
    }

    private fun collapseBatchesIfNeeded(): Boolean {
        if (batchMeans.size < 2 * targetBatches) {
            return false
        }
        val newCount = batchMeans.size / 2
        for (i in 0..<newCount) {
            val b1 = batchMeans[2 * i]
            val b2 = batchMeans[2 * i + 1]
            batchMeans[i] = (b1 + b2) / 2
        }

        // Remove the tail end of the list
        batchMeans.subList(newCount, batchMeans.size).clear()
        return true
    }
}
