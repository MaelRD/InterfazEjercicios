package com.example.appbasica.domain

data class MMM(val mayor: Int, val menor: Int, val media: Double)

class MMMCalculator {
    fun execute(nums: List<Int>): MMM {
        require(nums.isNotEmpty())
        return MMM(nums.max(), nums.min(), nums.average())
    }
}
