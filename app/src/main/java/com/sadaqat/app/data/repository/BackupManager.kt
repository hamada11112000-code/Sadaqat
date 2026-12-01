package com.sadaqat.app.data.repository

import android.content.Context
import android.net.Uri
import com.sadaqat.app.data.local.SadaqatDatabase
import com.sadaqat.app.data.model.Donation
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.Expense
import com.sadaqat.app.data.model.ExpenseShare
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * نسخ احتياطي واسترجاع لكل بيانات التطبيق بصيغة JSON.
 * يُمكن حفظ الملف في جوجل درايف أو واتساب، واسترجاعه لو حُذف التطبيق.
 */
class BackupManager(
    private val context: Context,
    private val db: SadaqatDatabase
) {

    private val donorDao = db.donorDao()
    private val donationDao = db.donationDao()
    private val expenseDao = db.expenseDao()

    /** يبني نص JSON كامل من قاعدة البيانات. */
    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Sadaqat")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val donors = JSONArray()
        db.query("SELECT * FROM donors", null).use { c ->
            while (c.moveToNext()) {
                donors.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("name", c.getString(c.getColumnIndexOrThrow("name")))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("colorIndex", c.getInt(c.getColumnIndexOrThrow("colorIndex")))
                        .put("createdAt", c.getLong(c.getColumnIndexOrThrow("createdAt")))
                )
            }
        }
        root.put("donors", donors)

        val donations = JSONArray()
        db.query("SELECT * FROM donations", null).use { c ->
            while (c.moveToNext()) {
                donations.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("donorId", c.getLong(c.getColumnIndexOrThrow("donorId")))
                        .put("amount", c.getDouble(c.getColumnIndexOrThrow("amount")))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("date", c.getLong(c.getColumnIndexOrThrow("date")))
                )
            }
        }
        root.put("donations", donations)

        val expenses = JSONArray()
        db.query("SELECT * FROM expenses", null).use { c ->
            while (c.moveToNext()) {
                expenses.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("title", c.getString(c.getColumnIndexOrThrow("title")))
                        .put("amount", c.getDouble(c.getColumnIndexOrThrow("amount")))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("date", c.getLong(c.getColumnIndexOrThrow("date")))
                )
            }
        }
        root.put("expenses", expenses)

        val shares = JSONArray()
        db.query("SELECT * FROM expense_shares", null).use { c ->
            while (c.moveToNext()) {
                shares.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("expenseId", c.getLong(c.getColumnIndexOrThrow("expenseId")))
                        .put("donorId", c.getLong(c.getColumnIndexOrThrow("donorId")))
                        .put("amount", c.getDouble(c.getColumnIndexOrThrow("amount")))
                )
            }
        }
        root.put("expenseShares", shares)

        root.toString(2)
    }

    /**
     * يكتب نسخة احتياطية تلقائية إلى مجلد اختاره المستخدم (إذن دائم).
     * يستبدل الملف السابق بنفس الاسم ليبقى هناك ملف واحد محدَّث.
     */
    suspend fun writeAutoBackupToTree(treeUriString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val treeUri = Uri.parse(treeUriString)
            val dir = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, treeUri)
                ?: return@runCatching false
            val name = "sadaqat_auto_backup.json"
            dir.findFile(name)?.delete()
            val file = dir.createFile("application/json", name) ?: return@runCatching false
            val json = exportToJson()
            context.contentResolver.openOutputStream(file.uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            true
        }.getOrDefault(false)
    }

    /** يكتب النسخة الاحتياطية إلى ملف اختاره المستخدم. */
    suspend fun exportToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val json = exportToJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            true
        }.getOrDefault(false)
    }

    /**
     * يستورد نسخة احتياطية ويستبدل كل البيانات الحالية.
     * يعيد عدد المتبرعين المسترجعين أو -1 عند الفشل.
     */
    suspend fun importFromUri(uri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            } ?: return@runCatching -1

            val root = JSONObject(text)
            // مسح البيانات الحالية (CASCADE يحذف المرتبط)
            db.clearAllTables()

            val donorDao = db.donorDao()
            val donationDao = db.donationDao()
            val expenseDao = db.expenseDao()

            val donors = root.optJSONArray("donors") ?: JSONArray()
            for (i in 0 until donors.length()) {
                val o = donors.getJSONObject(i)
                donorDao.insert(
                    Donor(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        notes = o.optString("notes", ""),
                        colorIndex = o.optInt("colorIndex", 0),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val donations = root.optJSONArray("donations") ?: JSONArray()
            for (i in 0 until donations.length()) {
                val o = donations.getJSONObject(i)
                donationDao.insert(
                    Donation(
                        id = o.getLong("id"),
                        donorId = o.getLong("donorId"),
                        amount = o.getDouble("amount"),
                        notes = o.optString("notes", ""),
                        date = o.getLong("date")
                    )
                )
            }

            val expenses = root.optJSONArray("expenses") ?: JSONArray()
            for (i in 0 until expenses.length()) {
                val o = expenses.getJSONObject(i)
                expenseDao.insertExpense(
                    Expense(
                        id = o.getLong("id"),
                        title = o.getString("title"),
                        amount = o.getDouble("amount"),
                        notes = o.optString("notes", ""),
                        date = o.getLong("date")
                    )
                )
            }

            val shares = root.optJSONArray("expenseShares") ?: JSONArray()
            val shareList = ArrayList<ExpenseShare>()
            for (i in 0 until shares.length()) {
                val o = shares.getJSONObject(i)
                shareList.add(
                    ExpenseShare(
                        id = o.getLong("id"),
                        expenseId = o.getLong("expenseId"),
                        donorId = o.getLong("donorId"),
                        amount = o.getDouble("amount")
                    )
                )
            }
            if (shareList.isNotEmpty()) expenseDao.insertShares(shareList)

            donors.length()
        }.getOrDefault(-1)
    }
}
