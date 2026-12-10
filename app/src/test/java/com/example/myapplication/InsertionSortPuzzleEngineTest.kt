package com.example.myapplication

import com.example.myapplication.data.algorithm.InsertionSortPuzzleEngine
import com.example.myapplication.data.algorithm.PuzzleOperationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InsertionSortPuzzleEngineTest {

    @Test
    fun `test standard array 5,10,7,9`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(5, 10, 7, 9))
        assertEquals(3, cards.size)

        // Pass 1: 10 stays at index 1
        assertEquals(PuzzleOperationType.ALREADY_SORTED, cards[0].operationType)
        assertEquals(listOf(5, 10, 7, 9), cards[0].expectedArray)

        // Pass 2: 7 moves to index 1
        assertEquals(PuzzleOperationType.INSERT, cards[1].operationType)
        assertEquals(1, cards[1].targetIndex)
        assertEquals(listOf(5, 7, 10, 9), cards[1].expectedArray)

        // Pass 3: 9 moves to index 2
        assertEquals(PuzzleOperationType.INSERT, cards[2].operationType)
        assertEquals(2, cards[2].targetIndex)
        assertEquals(listOf(5, 7, 9, 10), cards[2].expectedArray)
    }

    @Test
    fun `test already sorted array 1,2,3,4`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(1, 2, 3, 4))
        assertEquals(3, cards.size)
        assertTrue(cards.all { it.operationType == PuzzleOperationType.ALREADY_SORTED })
        assertEquals(listOf(1, 2, 3, 4), cards.last().expectedArray)
    }

    @Test
    fun `test reverse sorted array 4,3,2,1`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(4, 3, 2, 1))
        assertEquals(3, cards.size)
        assertEquals(listOf(3, 4, 2, 1), cards[0].expectedArray)
        assertEquals(listOf(2, 3, 4, 1), cards[1].expectedArray)
        assertEquals(listOf(1, 2, 3, 4), cards[2].expectedArray)
    }

    @Test
    fun `test duplicate values 5,5,3,3`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(5, 5, 3, 3))
        assertEquals(3, cards.size)
        assertEquals(listOf(5, 5, 3, 3), cards[0].expectedArray)
        assertEquals(listOf(3, 5, 5, 3), cards[1].expectedArray)
        assertEquals(listOf(3, 3, 5, 5), cards[2].expectedArray)
    }

    @Test
    fun `test negative numbers -3,0,2,-1`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(-3, 0, 2, -1))
        assertEquals(3, cards.size)
        assertEquals(listOf(-3, -1, 0, 2), cards.last().expectedArray)
    }

    @Test
    fun `test answer validation rejects wrong intermediate state`() {
        val cards = InsertionSortPuzzleEngine.generate(listOf(5, 10, 7, 9))
        val pass2 = cards[1]
        assertTrue(InsertionSortPuzzleEngine.validateAnswer(pass2, listOf(5, 7, 10, 9)))
        assertFalse(InsertionSortPuzzleEngine.validateAnswer(pass2, listOf(7, 5, 10, 9)))
    }
}
