package com.example.unscramble.ui

import androidx.lifecycle.ViewModel
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(): ViewModel(){

    private val _uiState: MutableStateFlow<GameUiState> = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private lateinit var currentWord: String

    private var usedWords:MutableSet<String> = mutableSetOf()

    private fun pickARandomWordAndScramble(): String{
        currentWord = allWords.random()
        if (usedWords.contains(currentWord)){
            return pickARandomWordAndScramble()
        }
        else{
            usedWords.add(currentWord)
            return shuffleCurrentWord(currentWord)
        }
    }

    private fun shuffleCurrentWord(currentWord: String): String{
        val temp = currentWord.toCharArray()
        temp.shuffle()
        while(temp.equals(currentWord)){
            shuffleCurrentWord(currentWord)
        }
        return String(temp)
    }

    fun resetGame(){
        usedWords.clear()
        _uiState.value = GameUiState(currentScrambledWord= pickARandomWordAndScramble())
    }
    init {
        resetGame()
    }
}