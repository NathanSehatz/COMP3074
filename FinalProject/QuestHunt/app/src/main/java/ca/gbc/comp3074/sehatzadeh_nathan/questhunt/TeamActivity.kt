package ca.gbc.comp3074.sehatzadeh_nathan.questhunt

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat

class TeamActivity : AppCompatActivity() {
    private lateinit var repository: QuestRepository
    private lateinit var txtMemberList: TextView
    private lateinit var spinnerTeamMembers: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_team)
        repository = QuestRepository(this)
        txtMemberList = findViewById(R.id.txtMemberList)
        spinnerTeamMembers = findViewById(R.id.spinnerTeamMembers)
        updateTeamList()

        findViewById<Button>(R.id.btnAddMember).setOnClickListener {
            showMemberForm(null)
        }
        findViewById<Button>(R.id.btnRemoveMember).setOnClickListener {
            val index = spinnerTeamMembers.selectedItemPosition - 1
            if (index < 0) {
                message("Please select a team member")
            } else {
                showMemberActions(index)
            }
        }
        findViewById<Button>(R.id.btnBackFromTeam).setOnClickListener { finish() }
    }

    private fun updateTeamList() {
        val members = repository.getTeamContacts()
        txtMemberList.text = members.mapIndexed { index, member ->
            "${index + 1}. ${member.name}"
        }.joinToString("\n")
        val items = listOf("Select Team member") + members.map { it.name }
        spinnerTeamMembers.adapter = ArrayAdapter(this, R.layout.spinner_member_item, items).apply {
            setDropDownViewResource(R.layout.spinner_member_item)
        }
    }

    private fun showMemberForm(index: Int?) {
        val members = repository.getTeamContacts().toMutableList()
        val member = index?.let { members.getOrNull(it) }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, 0, padding, padding)
        }
        fun field(hintText: String, value: String, type: Int): EditText {
            return EditText(this).apply {
                hint = hintText
                setSingleLine(true)
                inputType = type
                setText(value)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                typeface = ResourcesCompat.getFont(this@TeamActivity, R.font.qager)
                container.addView(this, LinearLayout.LayoutParams(-1, -2))
            }
        }
        val name = field("Name", member?.name.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val email = field("Email", member?.email.orEmpty(), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val phone = field("Phone", member?.phone.orEmpty(), InputType.TYPE_CLASS_PHONE)
        if (member?.name == "Player One (Leader)") name.isEnabled = false
        val dialog = AlertDialog.Builder(this, R.style.RetroDialogTheme)
            .setTitle(if (index == null) "Add Team Member" else "Edit Team Member")
            .setView(container)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val newName = name.text.toString().trim()
            val newEmail = email.text.toString().trim()
            val newPhone = phone.text.toString().trim()
            if (newName.isBlank()) {
                name.error = "Enter a name"
                return@setOnClickListener
            }
            if (members.withIndex().any { it.index != index && it.value.name.equals(newName, true) }) {
                name.error = "Name already exists"
                return@setOnClickListener
            }
            if (newEmail.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
                email.error = "Enter a valid email"
                return@setOnClickListener
            }
            if (newPhone.isNotEmpty() && newPhone.count { it.isDigit() } < 7) {
                phone.error = "Enter a valid phone number"
                return@setOnClickListener
            }
            val updated = QuestRepository.TeamMember(newName, newEmail, newPhone)
            if (index == null) members.add(updated) else members[index] = updated
            repository.saveTeamContacts(members)
            updateTeamList()
            dialog.dismiss()
            message("Team member saved!")
        }
    }

    private fun showMemberActions(index: Int) {
        val member = repository.getTeamContacts().getOrNull(index) ?: return
        val options = mutableListOf("View Contact", "Edit Member", "Email", "SMS", "Phone")
        if (member.name != "Player One (Leader)") options.add("Remove Member")
        AlertDialog.Builder(this, R.style.RetroDialogTheme)
            .setTitle(member.name)
            .setItems(options.toTypedArray()) { _, which ->
                when (options[which]) {
                    "View Contact" -> AlertDialog.Builder(this, R.style.RetroDialogTheme)
                        .setTitle(member.name)
                        .setMessage("Email: ${member.email.ifBlank { "Not set" }}\n\nPhone: ${member.phone.ifBlank { "Not set" }}")
                        .setPositiveButton("Close", null)
                        .show()
                    "Edit Member" -> showMemberForm(index)
                    "Email" -> contact(member.email, Intent.ACTION_SENDTO, "mailto")
                    "SMS" -> contact(member.phone, Intent.ACTION_SENDTO, "smsto")
                    "Phone" -> contact(member.phone, Intent.ACTION_DIAL, "tel")
                    "Remove Member" -> confirmRemoval(index, member.name)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmRemoval(index: Int, name: String) {
        AlertDialog.Builder(this, R.style.RetroDialogTheme)
            .setTitle("Confirm Removal")
            .setMessage("Are you sure you want to remove $name?")
            .setPositiveButton("Remove") { _, _ ->
                val members = repository.getTeamContacts().toMutableList()
                if (members.getOrNull(index)?.name == name && name != "Player One (Leader)") {
                    members.removeAt(index)
                    repository.saveTeamContacts(members)
                    updateTeamList()
                    message("$name removed from team")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun contact(value: String, action: String, scheme: String) {
        if (value.isBlank()) {
            message("Add contact information first")
            return
        }
        try {
            startActivity(Intent(action, Uri.fromParts(scheme, value, null)))
        } catch (_: ActivityNotFoundException) {
            message("No compatible application available")
        }
    }

    private fun message(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
}
