package com.example.last_try

import Task
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.Toast
import com.google.firebase.database.*




class MainActivity : AppCompatActivity(),
    AddTaskBottomSheet.OnTaskSavedListener {

    private lateinit var adapter: TaskAdapter
    private val taskList = mutableListOf<Task>()

    private val database = FirebaseDatabase.getInstance()
    private val taskRef = database.getReference("tasks")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerTasks)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        adapter = TaskAdapter(
            taskList,
            onEditClick = { task, position ->
                val sheet = AddTaskBottomSheet.newInstance(task, position)
                sheet.setListener(this)
                sheet.show(supportFragmentManager, "EditTask")
            },
            onDeleteClick = { position ->
                deleteTask(position)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fabAdd.setOnClickListener {
            val sheet = AddTaskBottomSheet.newInstance(null, -1)
            sheet.setListener(this)
            sheet.show(supportFragmentManager, "AddTask")
        }

        loadTasks()
    }

    // 🔥 ADD
    override fun onTaskAdded(task: Task) {
        val key = taskRef.push().key ?: return
        task.id = key

        taskRef.child(key).setValue(task)
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show()
            }
    }

    // 🔥 UPDATE
    override fun onTaskUpdated(task: Task, position: Int) {
        taskRef.child(task.id).setValue(task)
    }

    // 🔥 DELETE
    private fun deleteTask(position: Int) {
        val task = taskList[position]
        taskRef.child(task.id).removeValue()
    }

    // 🔥 LOAD (REALTIME LISTENER)
    private fun loadTasks() {
        taskRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    task?.let { taskList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }

        })
    }
}
