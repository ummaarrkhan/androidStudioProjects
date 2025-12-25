package com.example.last_try

import Task
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddTaskBottomSheet : BottomSheetDialogFragment() {

    interface OnTaskSavedListener {
        fun onTaskAdded(task: Task)
        fun onTaskUpdated(task: Task, position: Int)
    }

    private var listener: OnTaskSavedListener? = null
    private var editPosition: Int = -1
    private var selectedCategory: String = "Personal"

    fun setListener(listener: OnTaskSavedListener) {
        this.listener = listener
    }

    companion object {
        private const val ARG_TASK = "arg_task"
        private const val ARG_POSITION = "arg_position"

        fun newInstance(task: Task?, position: Int): AddTaskBottomSheet {
            val sheet = AddTaskBottomSheet()
            val args = Bundle()
            args.putSerializable(ARG_TASK, task)
            args.putInt(ARG_POSITION, position)
            sheet.arguments = args
            return sheet
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.bottom_sheet_add_task, container, false)

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDesc = view.findViewById<EditText>(R.id.etDesc)
        val btnAdd = view.findViewById<Button>(R.id.btnAddTask)
        val titleText = view.findViewById<TextView>(R.id.sheetTitle)

        // Category buttons
        val btnPersonal = view.findViewById<Button>(R.id.btnPersonal)
        val btnWork = view.findViewById<Button>(R.id.btnWork)
        val btnLearning = view.findViewById<Button>(R.id.btnLearning)
        val btnHealth = view.findViewById<Button>(R.id.btnHealth)

        val categoryButtons = listOf(
            btnPersonal to "Personal",
            btnWork to "Work",
            btnLearning to "Learning",
            btnHealth to "Health"
        )

        fun selectCategory(button: Button, category: String) {
            categoryButtons.forEach { it.first.isSelected = false }
            button.isSelected = true
            selectedCategory = category
        }

        categoryButtons.forEach { (button, category) ->
            button.setOnClickListener {
                selectCategory(button, category)
            }
        }

        // Default selection
        selectCategory(btnPersonal, "Personal")

        val task = arguments?.getSerializable(ARG_TASK) as? Task
        editPosition = arguments?.getInt(ARG_POSITION) ?: -1

        // ---- EDIT MODE ----
        task?.let {
            titleText.text = "Edit Task"
            btnAdd.text = "Update Task"

            etTitle.setText(it.title)
            etDesc.setText(it.description)

            categoryButtons.firstOrNull { pair ->
                pair.second == it.category
            }?.let { pair ->
                selectCategory(pair.first, pair.second)
            }
        }

        btnAdd.setOnClickListener {
            val title = etTitle.text.toString().trim()
            if (title.isEmpty()) {
                etTitle.error = "Title required"
                return@setOnClickListener
            }

            val desc = etDesc.text.toString().trim()

            if (task == null) {
                listener?.onTaskAdded(
                    Task(
                        title = title,
                        description = desc,
                        category = selectedCategory
                    )
                )
            } else {
                task.title = title
                task.description = desc
                task.category = selectedCategory
                listener?.onTaskUpdated(task, editPosition)
            }

            dismiss()
        }

        return view
    }
}
