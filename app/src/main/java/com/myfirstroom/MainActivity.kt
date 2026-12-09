package com.myfirstroom

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.myfirstroom.database.Note
import com.myfirstroom.database.NoteRoomDatabase
import com.myfirstroom.databinding.ActivityMainBinding
import com.myfirstroom.helper.TambahData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var DB: NoteRoomDatabase
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)

        adapterN = adapterNote(arNote)
        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = adapterN
        }

        adapterN.setOnItemClickCallback(object : adapterNote.OnItemClickCallback {
            override fun delData(note: Note) {
                CoroutineScope(Dispatchers.IO).async {
                    DB.noteDao().delete(note)
                    val notes = DB.noteDao().selectAll()
                    withContext(Dispatchers.Main) {
                        adapterN.isiData(notes)
                    }
                }
            }
        })

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, TambahData::class.java)
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.IO).async {
            val notes = DB.noteDao().selectAll()
            withContext(Dispatchers.Main) {
                adapterN.isiData(notes)
            }
        }
    }
}