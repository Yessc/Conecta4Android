package com.example.conecta4

import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.view.animation.Animation


class MainActivity : AppCompatActivity() {

    private val filas = 6
    private val columnas = 7
    private lateinit var tablero: Array<Array<ImageView>>
    private var turno = 1
    private var juegoTerminado = false
    private var ganador = false
    private lateinit var animacion: android.view.animation.Animation
    private var boardState: Array<Array<Int>> = Array(filas) { Array(columnas) { 0 } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        animacion = AnimationUtils.loadAnimation(this, R.anim.animacion_ficha)
        val boardLayout = findViewById<TableLayout>(R.id.boardLayout)

        tablero = Array(filas) { row ->
            Array(columnas) { col ->
                val imageView = ImageView(this)
                imageView.setImageResource(R.drawable.ficha_empty)
                imageView.layoutParams = TableRow.LayoutParams(120, 120)
                imageView.adjustViewBounds = true
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setPadding(4, 4, 4, 4)
                imageView
            }
        }


        //Le agrego las row y columnas a mi tablero del xml
        for (row in 0 until filas) {
            val tableRow = TableRow(this)
            tableRow.layoutParams = TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT,
                TableLayout.LayoutParams.WRAP_CONTENT
            )

            for (col in 0 until columnas) {
                tableRow.addView(tablero[row][col])
            }

            boardLayout.addView(tableRow)
        }

        for (col in 0 until columnas) {
            val buttonId = resources.getIdentifier("btnCol$col", "id", packageName)
            val button = findViewById<Button>(buttonId)
            button.setOnClickListener { jugar(col) }
        }
    }
    private fun jugar(column: Int) {
        if (juegoTerminado) {
            Toast.makeText(this, "El juego ha terminado. ¡Reinicia para jugar de nuevo!", Toast.LENGTH_SHORT).show()
            return
        }
        var filaDondeCayo = -1
        for (row in filas - 1 downTo 0) {
            // **Usa boardState para verificar si está vacía (0)**
            if (boardState[row][column] == 0) {
                filaDondeCayo = row
                break
            }
        }

        if (filaDondeCayo == -1) {
            Toast.makeText(this, "Columna llena", Toast.LENGTH_SHORT).show()
            return // La columna está llena
        }

        // 2. Actualiza la vista (ImageView) y el estado lógico
        val fichaDrawable = if (turno == 1) R.drawable.ficha_roja else R.drawable.ficha_azul
        val cell = tablero[filaDondeCayo][column]

        // Actualiza la ImageView
        cell.setImageResource(fichaDrawable)
        cell.startAnimation(animacion)

        // **Actualiza el estado LÓGICO del tablero con el jugador actual**
        boardState[filaDondeCayo][column] = turno

        val hayVictoria = comprobarVictoria(filaDondeCayo, column)

        if (hayVictoria) {
            ganador = true
            val mensajeVictoria = if (turno == 1) "¡ROJO ha ganado!" else "¡AZUL ha ganado!"
            Toast.makeText(this, mensajeVictoria, Toast.LENGTH_LONG).show()
            juegoTerminado = true

        } else {
                // Cambiamos al siguiente jugador
               turno = if (turno == 1) 2 else 1

        }
    }
    private fun comprobarVictoria(fila: Int, columna: Int): Boolean {
        // 1. Obtener el jugador que acaba de jugar
        val jugador = boardState[fila][columna]
        if (jugador == 0) return false // No debería pasar si se llama correctamente

        // 2. Definir las 4 direcciones clave (Horizontal, Vertical, 2 Diagonales)
        val direcciones = listOf(
            Pair(0, 1),   // Horizontal (derecha)
            Pair(1, 0),   // Vertical (abajo)
            Pair(1, 1),   // Diagonal Abajo-Derecha
            Pair(1, -1)   // Diagonal Abajo-Izquierda
        )

        for ((dr, dc) in direcciones) {

            val count1 = contarFichas(fila, columna, jugador, dr, dc)
            val count2 = contarFichas(fila, columna, jugador, -dr, -dc)

            // Suma las cuentas (count1 y count2) y resta 1 para no contar dos veces la ficha central
            if (count1 + count2 - 1 >= 4) {
                return true
            }
        }

        return false
    }


    private fun contarFichas(r: Int, c: Int, jugador: Int, dr: Int, dc: Int): Int {
        var count = 0
        var currR = r
        var currC = c

        while (currR in 0 until filas && currC in 0 until columnas && boardState[currR][currC] == jugador) {
            count++
            currR += dr
            currC += dc
        }
        return count
    }
    /*private fun comprobarVictoria(fila: Int, columna: Int): Boolean {
        if (juegoTerminado) return false
        val ficha = tablero[fila][columna].drawable
        Log.d("Conecta4", "Comprobando victoria para la ficha: $ficha")
        // Fila (Horizontal)
        var contador = 0
        for (c in 0 until columnas) {
            if (tablero[fila][c].drawable == ficha) {  // Comparamos si las fichas son iguales
                contador++
                if (contador == 4) {
                    return true
                }
            } else {
                contador = 0  // Si no son iguales, reiniciamos el contador
            }
        }

        // Columna (Vertical)
        contador = 0
        for (f in 0 until filas) {
            if (tablero[f][columna].drawable == ficha) {  // Comparamos si las fichas son iguales
                contador++
                if (contador == 4) {

                    return true
                }
            } else {
                contador = 0  // Si no son iguales, reiniciamos el contador
            }
        }

        // Diagonal de arriba-izquierda a abajo-derecha
        contador = 0
        var startRow = fila
        var startCol = columna
        // Retrocedemos
        while (startRow > 0 && startCol > 0) {
            startRow--
            startCol--
        }
        for (f in startRow until filas) {
            var c = startCol + (f - startRow)
            if (c in 0 until columnas) {
                if (tablero[f][c].drawable == ficha) {  // Comparamos si las fichas son iguales
                    contador++
                    if (contador == 4) {

                        return true
                    }
                } else {
                    contador = 0  // Si no son iguales, reiniciamos el contador
                }
            }
        }

        // Diagonal de abajo-izquierda a arriba-derecha
        contador = 0
        startRow = fila
        startCol = columna
        while (startRow < filas - 1 && startCol > 0) {
            startRow++
            startCol--
        }
        for (f in startRow downTo 0) {
            var c = startCol + (startRow - f)
            if (c in 0 until columnas) {
                if (tablero[f][c].drawable == ficha) {
                    contador++
                    if (contador == 4) {

                        return true
                    }
                } else {
                    contador = 0
                }
            }
        }

        return false
    }*/

    /*private fun declararGanador(ficha: Drawable) {

        juegoTerminado = true
        // Verifica qué jugador ganó según el color de la ficha
        val ganador = if (ficha == resources.getDrawable(R.drawable.ficha_roja, null).constantState) {
            "Jugador 1 (Rojo)"
        } else {
            "Jugador 2 (Azul)"
        }

        // Muestra un mensaje Toast con el ganador
        Toast.makeText(this, "$ganador ha ganado!", Toast.LENGTH_LONG).show()

        // Deshabilitar los botones de las columnas para que no se pueda seguir jugando
        for (col in 0 until columnas) {
            val buttonId = resources.getIdentifier("btnCol$col", "id", packageName)
            val button = findViewById<Button>(buttonId)
            button.isEnabled = false  // Deshabilita el botón
        }


        Handler(Looper.getMainLooper()).postDelayed({
            reiniciarJuego()
            // Habilita de nuevo los botones para permitir un nuevo juego
            for (col in 0 until columnas) {
                val buttonId = resources.getIdentifier("btnCol$col", "id", packageName)
                val button = findViewById<Button>(buttonId)
                button.isEnabled = true
            }
        }, 3000)  // Retraso de 3 segundos antes de reiniciar
    }*/

    private fun reiniciarJuego() {
        for (row in 0 until filas) {
            for (col in 0 until columnas) {
                tablero[row][col].setImageResource(R.drawable.ficha_empty)
            }
        }
        turno = 1
    }


}



