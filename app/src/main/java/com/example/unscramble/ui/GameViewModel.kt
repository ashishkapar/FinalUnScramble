package com.example.unscramble.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(): ViewModel(){

    private val _uiState: MutableStateFlow<GameUiState> = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    var userGuess by mutableStateOf("")
        private set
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
        while(temp.toString() == currentWord){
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

    fun updateUserGuess(guessedWord: String){
        userGuess  = guessedWord
    }


    fun checkUserGuess(){
        if(userGuess.equals(currentWord,ignoreCase = true)){
            val updatedScore = _uiState.value.score.plus(SCORE_INCREASE)
            updateGameState(updatedScore)
        }
        else{
            _uiState.update {currentState->
                currentState.copy(isGuessedWordWrong = true)
            }
        }
        updateUserGuess("")
    }


    private fun updateGameState(updatedScore: Int){
        if (usedWords.size== MAX_NO_OF_WORDS){
            _uiState.update {currentState->
                currentState.copy(
                    isGuessedWordWrong = false,

                    score = updatedScore,
                    isGameOver = true

                )
            }
        }
        else{
            _uiState.update {currentState->
                currentState.copy(
                    isGuessedWordWrong = false,
                    currentScrambledWord = pickARandomWordAndScramble(),
                    score = updatedScore,
                    currentWordCount = currentState.currentWordCount.inc()

                )
            }
        }
    }

    fun skipWord(){
        updateGameState(_uiState.value.score)
        updateUserGuess("")
    }


}