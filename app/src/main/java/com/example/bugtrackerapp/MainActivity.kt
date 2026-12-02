
package com.example.bugtrackerapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bugtrackerapp.data.DatabaseProvider
import com.example.bugtrackerapp.data.Issue
import com.example.bugtrackerapp.network.RetrofitClient
import com.example.bugtrackerapp.repository.IssueRepository
import com.example.bugtrackerapp.viewmodel.IssueViewModel
import com.example.bugtrackerapp.viewmodel.IssueViewModelFactory
import com.example.bugtrackerapp.worker.SyncScheduler
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val repository by lazy {
        IssueRepository(
            DatabaseProvider.getDatabase(this).issueDao(),
            RetrofitClient.api
        )
    }

    private val issueViewModel: IssueViewModel by viewModels {
        IssueViewModelFactory(repository)
    }

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spPriority: Spinner
    private lateinit var spStatus: Spinner
    private lateinit var btnAddIssue: Button
    private lateinit var issuesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        SyncScheduler.scheduleSync(this)

        initializeViews()
        setupInsets()
        setupFormListeners()
        observeFormState()
        observeIssues()
    }

    private fun initializeViews() {
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        spPriority = findViewById(R.id.spPriority)
        spStatus = findViewById(R.id.spStatus)
        btnAddIssue = findViewById(R.id.btnAddIssue)
        issuesContainer = findViewById(R.id.issuesContainer)
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                view.paddingLeft,
                view.paddingTop + systemBars.top,
                view.paddingRight,
                view.paddingBottom + systemBars.bottom
            )

            insets
        }
    }

    private fun setupFormListeners() {

        etTitle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                issueViewModel.updateTitle(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        etDescription.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                issueViewModel.updateDescription(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        spPriority.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    issueViewModel.updatePriority(
                        spPriority.selectedItem.toString()
                    )
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }

        spStatus.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    issueViewModel.updateStatus(
                        spStatus.selectedItem.toString()
                    )
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }

        btnAddIssue.setOnClickListener {
            addNewIssue()
        }
    }

    private fun observeFormState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    issueViewModel.title.collect { value ->
                        if (etTitle.text.toString() != value) {
                            etTitle.setText(value)
                            etTitle.setSelection(value.length)
                        }
                    }
                }

                launch {
                    issueViewModel.description.collect { value ->
                        if (etDescription.text.toString() != value) {
                            etDescription.setText(value)
                            etDescription.setSelection(value.length)
                        }
                    }
                }

                launch {
                    issueViewModel.priority.collect { value ->
                        val position = (0 until spPriority.count)
                            .firstOrNull {
                                spPriority.getItemAtPosition(it).toString() == value
                            }

                        if (position != null) {
                            spPriority.setSelection(position)
                        }
                    }
                }

                launch {
                    issueViewModel.status.collect { value ->
                        val position = (0 until spStatus.count)
                            .firstOrNull {
                                spStatus.getItemAtPosition(it).toString() == value
                            }

                        if (position != null) {
                            spStatus.setSelection(position)
                        }
                    }
                }
            }
        }
    }

    private fun addNewIssue() {

        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (title.isEmpty()) {
            etTitle.error = "Issue title is required"
            etTitle.requestFocus()

            Toast.makeText(
                this,
                "Please enter an issue title before submitting.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (description.isEmpty()) {
            etDescription.error = "Issue description is required"
            etDescription.requestFocus()

            Toast.makeText(
                this,
                "Please describe the issue before submitting.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val newIssue = Issue(
            title = title,
            description = description,
            priority = spPriority.selectedItem.toString(),
            status = spStatus.selectedItem.toString()
        )

        issueViewModel.addIssue(newIssue) {
            SyncScheduler.scheduleImmediateSync(this@MainActivity)
        }
        issueViewModel.updateTitle("")
        issueViewModel.updateDescription("")
        issueViewModel.updatePriority("Medium")
        issueViewModel.updateStatus("Open")

        Toast.makeText(
            this,
            "Issue added successfully",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun observeIssues() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                issueViewModel.issues.collect { issues ->
                    displayIssues(issues)
                }
            }
        }
    }

    private fun displayIssues(issues: List<Issue>) {

        issuesContainer.removeAllViews()

        if (issues.isEmpty()) {
            val emptyMessage = TextView(this).apply {
                text = "No issues reported yet."
                textSize = 16f
                setPadding(12, 20, 12, 20)
            }

            issuesContainer.addView(emptyMessage)
            return
        }

        for (issue in issues) {

            val issueCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 16, 20, 16)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }

            val issueDetails = TextView(this).apply {
                text = """
                    ${issue.title}
                    
                    ${issue.description}
                    
                    Priority: ${issue.priority}
                    Status: ${issue.status}
                """.trimIndent()

                textSize = 16f
                setTextColor(0xFF263238.toInt())
            }

            val resolveButton = Button(this).apply {
                text = "Mark as Resolved"
                setOnClickListener {
                    issueViewModel.updateIssue(
                        issue.copy(status = "Resolved")
                    )
                }
            }


            val editButton = Button(this).apply {
                text = "Edit Issue"

                setOnClickListener {
                    val dialogLayout = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(40, 20, 40, 10)
                    }

                    val titleInput = EditText(this@MainActivity).apply {
                        setText(issue.title)
                        hint = "Issue Title"
                    }

                    val descriptionInput = EditText(this@MainActivity).apply {
                        setText(issue.description)
                        hint = "Issue Description"
                        minLines = 3
                    }

                    val priorityLabel = TextView(this@MainActivity).apply {
                        text = "Priority"
                    }

                    val priorityInput = Spinner(this@MainActivity).apply {
                        adapter = spPriority.adapter
                        setSelection(
                            (0 until count).firstOrNull {
                                getItemAtPosition(it).toString() == issue.priority
                            } ?: 1
                        )
                    }

                    val statusLabel = TextView(this@MainActivity).apply {
                        text = "Status"
                    }

                    val statusInput = Spinner(this@MainActivity).apply {
                        adapter = spStatus.adapter
                        setSelection(
                            (0 until count).firstOrNull {
                                getItemAtPosition(it).toString() == issue.status
                            } ?: 0
                        )
                    }

                    dialogLayout.addView(titleInput)
                    dialogLayout.addView(descriptionInput)
                    dialogLayout.addView(priorityLabel)
                    dialogLayout.addView(priorityInput)
                    dialogLayout.addView(statusLabel)
                    dialogLayout.addView(statusInput)

                    androidx.appcompat.app.AlertDialog.Builder(this@MainActivity)
                        .setTitle("Edit Issue")
                        .setView(dialogLayout)
                        .setPositiveButton("Save") { _, _ ->
                            val updatedTitle = titleInput.text.toString().trim()
                            val updatedDescription =
                                descriptionInput.text.toString().trim()

                            if (updatedTitle.isNotEmpty() &&
                                updatedDescription.isNotEmpty()
                            ) {
                                issueViewModel.updateIssue(
                                    issue.copy(
                                        title = updatedTitle,
                                        description = updatedDescription,
                                        priority = priorityInput.selectedItem.toString(),
                                        status = statusInput.selectedItem.toString()
                                    )
                                )

                                Toast.makeText(
                                    this@MainActivity,
                                    "Issue updated successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Title and description cannot be empty",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }


            val deleteButton = Button(this).apply {
                text = "Delete Issue"
                setOnClickListener {
                    issueViewModel.deleteIssue(issue)

                    Toast.makeText(
                        this@MainActivity,
                        "Issue deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            issueCard.addView(issueDetails)
            issueCard.addView(editButton)
            issueCard.addView(resolveButton)
            issueCard.addView(deleteButton)


            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            layoutParams.bottomMargin = 16

            issuesContainer.addView(issueCard, layoutParams)
        }
    }
}
