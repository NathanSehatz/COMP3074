package ca.gbc.comp3074.sehatzadeh_nathan.questhunt

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class QuestRepository(context: Context) {

    private val preferences = context.getSharedPreferences(
        "QuestHuntProgress",
        Context.MODE_PRIVATE
    )

    fun isChallengeCompleted(locationId: Int): Boolean {
        return preferences.getBoolean("location_$locationId", false)
    }

    fun completeChallenge(locationId: Int) {
        preferences.edit()
            .putBoolean("location_$locationId", true)
            .apply()
    }

    fun getPointRating(locationId: Int): Float {
        return preferences.getFloat("rating_$locationId", 0f)
    }

    fun setPointRating(locationId: Int, rating: Float) {
        preferences.edit()
            .putFloat("rating_$locationId", rating)
            .apply()
    }

    fun getCompletedCount(): Int {
        return (1..3).count { isChallengeCompleted(it) }
    }

    fun getCompletionPercentage(): Int {
        return getCompletedCount() * 100 / 3
    }

    data class TeamMember(val name: String, val email: String = "", val phone: String = "")

    fun getTeamContacts(): List<TeamMember> {
        val saved = preferences.getString("team_contacts", null)
        if (saved == null) {
            val names = preferences.getString("team_members", "Player One (Leader),Player Two,Player Three") ?: ""
            return names.split(",").filter { it.isNotBlank() }.map { TeamMember(it) }
        }
        val array = JSONArray(saved)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            TeamMember(item.getString("name"), item.optString("email"), item.optString("phone"))
        }
    }

    fun saveTeamContacts(members: List<TeamMember>) {
        val array = JSONArray()
        members.forEach { member ->
            array.put(JSONObject().put("name", member.name).put("email", member.email).put("phone", member.phone))
        }
        preferences.edit().putString("team_contacts", array.toString()).apply()
    }

    fun getTeamMembers(): List<String> = getTeamContacts().map { it.name }

    fun addTeamMember(name: String) {
        saveTeamContacts(getTeamContacts() + TeamMember(name))
    }

    fun removeTeamMember(name: String) {
        val members = getTeamContacts().toMutableList()
        val index = members.indexOfFirst { it.name == name }
        if (index >= 0 && name != "Player One (Leader)") {
            members.removeAt(index)
            saveTeamContacts(members)
        }
    }
}
