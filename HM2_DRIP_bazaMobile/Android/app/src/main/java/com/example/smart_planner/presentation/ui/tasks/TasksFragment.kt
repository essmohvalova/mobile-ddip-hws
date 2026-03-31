package com.example.smart_planner.presentation.ui.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smart_planner.R
import com.example.smart_planner.presentation.ui.tasks.TaskAdapter
import com.example.smart_planner.data.repository.tasks.TaskRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TasksFragment : Fragment() {

    companion object {
        const val REQUEST_CODE_ADD_TASK = 1001
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var textNoTasks: TextView
    private lateinit var taskAdapter: TaskAdapter
    @Inject
    lateinit var taskRepository: TaskRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tasks, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view)
        textNoTasks = view.findViewById(R.id.text_no_tasks)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        taskAdapter = TaskAdapter(taskRepository.getAllTasks()) { task, isCompleted ->
            val updatedTask = task.copy(isCompleted = isCompleted)

            taskRepository.updateTask(updatedTask)

            val status = if (isCompleted) "выполнена" else "не выполнена"
            Toast.makeText(
                requireContext(),
                "Задача \"${task.title}\" отмечена как $status",
                Toast.LENGTH_SHORT
            ).show()
        }

        recyclerView.adapter = taskAdapter

        parentFragmentManager.setFragmentResultListener("task_added", this) { _, _ ->
            updateTasksList()
        }

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateTasksList()
    }

    private fun updateTasksList() {
        val tasks = taskRepository.getAllTasks().sortedBy { it.isCompleted }
        taskAdapter = TaskAdapter(tasks) { task, isCompleted ->
            val updatedTask = task.copy(isCompleted = isCompleted)
            taskRepository.updateTask(updatedTask)

            updateTasksList()

            val status = if (isCompleted) "выполнена" else "не выполнена"
            Toast.makeText(
                requireContext(),
                "Задача \"${task.title}\" отмечена как $status",
                Toast.LENGTH_SHORT
            ).show()
        }
        recyclerView.adapter = taskAdapter
        updateUI()
    }

    private fun updateUI() {
        val hasTasks = taskRepository.getAllTasks().isNotEmpty()

        if (hasTasks) {
            textNoTasks.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        } else {
            textNoTasks.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            textNoTasks.text = "Нажми + чтобы добавить задачу"
        }
    }
}