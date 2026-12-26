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
                        .put("method", c.getString(c.getColumnIndexOrThrow("method")))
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
                        .put("archived", c.getInt(c.getColumnIndexOrThrow("archived")))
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

        val sections = JSONArray()
        db.query("SELECT * FROM sections", null).use { c ->
            while (c.moveToNext()) {
                val parentIdx = c.getColumnIndexOrThrow("parentId")
                sections.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("name", c.getString(c.getColumnIndexOrThrow("name")))
                        .put("parentId", if (c.isNull(parentIdx)) JSONObject.NULL else c.getLong(parentIdx))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("colorIndex", c.getInt(c.getColumnIndexOrThrow("colorIndex")))
                        .put("createdAt", c.getLong(c.getColumnIndexOrThrow("createdAt")))
                )
            }
        }
        root.put("sections", sections)

        val cases = JSONArray()
        db.query("SELECT * FROM cases", null).use { c ->
            while (c.moveToNext()) {
                cases.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("sectionId", c.getLong(c.getColumnIndexOrThrow("sectionId")))
                        .put("name", c.getString(c.getColumnIndexOrThrow("name")))
                        .put("description", c.getString(c.getColumnIndexOrThrow("description")))
                        .put("phone", c.getString(c.getColumnIndexOrThrow("phone")))
                        .put("amountNeeded", c.getDouble(c.getColumnIndexOrThrow("amountNeeded")))
                        .put("status", c.getString(c.getColumnIndexOrThrow("status")))
                        .put("createdAt", c.getLong(c.getColumnIndexOrThrow("createdAt")))
                )
            }
        }
        root.put("cases", cases)

        val recurring = JSONArray()
        db.query("SELECT * FROM recurring_donations", null).use { c ->
            while (c.moveToNext()) {
                recurring.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("name", c.getString(c.getColumnIndexOrThrow("name")))
                        .put("amount", c.getDouble(c.getColumnIndexOrThrow("amount")))
                        .put("frequency", c.getString(c.getColumnIndexOrThrow("frequency")))
                        .put("nextDueDate", c.getLong(c.getColumnIndexOrThrow("nextDueDate")))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("colorIndex", c.getInt(c.getColumnIndexOrThrow("colorIndex")))
                        .put("active", c.getInt(c.getColumnIndexOrThrow("active")))
                        .put("createdAt", c.getLong(c.getColumnIndexOrThrow("createdAt")))
                )
            }
        }
        root.put("recurringDonations", recurring)

        val recurringPayments = JSONArray()
        db.query("SELECT * FROM recurring_payments", null).use { c ->
            while (c.moveToNext()) {
                recurringPayments.put(
                    JSONObject()
                        .put("id", c.getLong(c.getColumnIndexOrThrow("id")))
                        .put("recurringId", c.getLong(c.getColumnIndexOrThrow("recurringId")))
                        .put("amount", c.getDouble(c.getColumnIndexOrThrow("amount")))
                        .put("notes", c.getString(c.getColumnIndexOrThrow("notes")))
                        .put("expenseId", c.getLong(c.getColumnIndexOrThrow("expenseId")))
                        .put("date", c.getLong(c.getColumnIndexOrThrow("date")))
                )
            }
        }
        root.put("recurringPayments", recurringPayments)

        root.toString(2)
    }

    /**
     * يكتب نسخة احتياطية تلقائية إلى مجلد اختاره المستخدم (إذن دائم).
     * يستبدل الملف السابق بنفس الاسم ليبقى هناك ملف واحد محدَّث.
     */
    suspend fun writeAutoBackupToTree(treeUriString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            // حماية: لا نكتب نسخة فارغة فوق نسخة سليمة أبداً
            if (!hasData()) return@runCatching false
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

    /**
     * يكتب نسخة مؤرّخة (لا تدهس السابقة) في المجلد المختار، ويبقي آخر 12 نسخة دورية.
     * للنسخ الاحتياطي الدوري التلقائي.
     */
    suspend fun writeDatedBackupToTree(treeUriString: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasData()) return@runCatching false
            val treeUri = Uri.parse(treeUriString)
            val dir = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, treeUri)
                ?: return@runCatching false
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd_HHmm", java.util.Locale.US)
            val name = "sadaqat_${sdf.format(java.util.Date())}.json"
            val file = dir.createFile("application/json", name) ?: return@runCatching false
            val json = exportToJson()
            context.contentResolver.openOutputStream(file.uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            // إبقاء آخر 12 نسخة دورية فقط
            dir.listFiles()
                .filter { it.name?.startsWith("sadaqat_") == true && it.name?.endsWith(".json") == true }
                .sortedBy { it.lastModified() }
                .dropLast(12)
                .forEach { it.delete() }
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
            importJson(text)
        }.getOrDefault(-1)
    }

    /** يستورد نسخة من نص JSON ويستبدل كل البيانات. يعيد عدد المتبرعين. */
    private suspend fun importJson(text: String): Int {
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
                        method = o.optString("method", com.sadaqat.app.data.model.PaymentMethods.CASH),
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
                        archived = o.optInt("archived", 0) == 1,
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

            val sectionDao = db.sectionDao()
            val caseDao = db.caseDao()
            val recurringDao = db.recurringDao()

            val sections = root.optJSONArray("sections") ?: JSONArray()
            for (i in 0 until sections.length()) {
                val o = sections.getJSONObject(i)
                sectionDao.insert(
                    com.sadaqat.app.data.model.Section(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        parentId = if (o.isNull("parentId")) null else o.getLong("parentId"),
                        notes = o.optString("notes", ""),
                        colorIndex = o.optInt("colorIndex", 0),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val cases = root.optJSONArray("cases") ?: JSONArray()
            for (i in 0 until cases.length()) {
                val o = cases.getJSONObject(i)
                caseDao.insert(
                    com.sadaqat.app.data.model.BeneficiaryCase(
                        id = o.getLong("id"),
                        sectionId = o.getLong("sectionId"),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        phone = o.optString("phone", ""),
                        amountNeeded = o.optDouble("amountNeeded", 0.0),
                        status = o.optString("status", com.sadaqat.app.data.model.CaseStatus.OPEN),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val recurring = root.optJSONArray("recurringDonations") ?: JSONArray()
            for (i in 0 until recurring.length()) {
                val o = recurring.getJSONObject(i)
                recurringDao.insert(
                    com.sadaqat.app.data.model.RecurringDonation(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        amount = o.getDouble("amount"),
                        frequency = o.optString("frequency", com.sadaqat.app.data.model.Frequency.MONTHLY),
                        nextDueDate = o.getLong("nextDueDate"),
                        notes = o.optString("notes", ""),
                        colorIndex = o.optInt("colorIndex", 0),
                        active = o.optInt("active", 1) == 1,
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val recurringPayments = root.optJSONArray("recurringPayments") ?: JSONArray()
            for (i in 0 until recurringPayments.length()) {
                val o = recurringPayments.getJSONObject(i)
                recurringDao.insertPayment(
                    com.sadaqat.app.data.model.RecurringPayment(
                        id = o.getLong("id"),
                        recurringId = o.getLong("recurringId"),
                        amount = o.getDouble("amount"),
                        notes = o.optString("notes", ""),
                        expenseId = o.optLong("expenseId", 0),
                        date = o.getLong("date")
                    )
                )
            }

            return donors.length()
    }

    // ============ شبكة الأمان: نسخ احتياطية داخلية تلقائية ============
    // تُحفظ داخل التطبيق وتنجو حتى لو أُعيد إنشاء قاعدة البيانات.

    private val snapshotDir: java.io.File
        get() = java.io.File(context.filesDir, "snapshots").apply { mkdirs() }

    /** هل يوجد أي بيانات فعلية في القاعدة؟ */
    suspend fun hasData(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            db.query(
                "SELECT (SELECT COUNT(*) FROM donors)+(SELECT COUNT(*) FROM expenses)" +
                    "+(SELECT COUNT(*) FROM recurring_donations)+(SELECT COUNT(*) FROM sections)" +
                    "+(SELECT COUNT(*) FROM cases) AS c", null
            ).use { c -> if (c.moveToFirst()) count = c.getInt(0) }
            count > 0
        }.getOrDefault(false)
    }

    /** يحدّث النسخة الداخلية الأحدث (مع كل تغيير)؛ لا يكتب إن كانت القاعدة فارغة. */
    suspend fun writeLatestSnapshot() = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasData()) return@runCatching
            java.io.File(snapshotDir, "latest.json").writeText(exportToJson(), Charsets.UTF_8)
        }
    }

    /** يحفظ لقطة مؤرّخة عند بدء التطبيق ويبقي آخر 10 فقط. */
    suspend fun rotateDatedSnapshot() = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasData()) return@runCatching
            val name = "snap_${System.currentTimeMillis()}.json"
            java.io.File(snapshotDir, name).writeText(exportToJson(), Charsets.UTF_8)
            snapshotDir.listFiles { f -> f.name.startsWith("snap_") }
                ?.sortedBy { it.lastModified() }
                ?.dropLast(10)
                ?.forEach { it.delete() }
        }
    }

    /** أحدث نسخة داخلية تحتوي بيانات، إن وُجدت. */
    fun latestSnapshotFile(): java.io.File? {
        val f = java.io.File(snapshotDir, "latest.json")
        return if (f.exists() && f.length() > 10) f else null
    }

    /** كل النسخ الداخلية (الأحدث أولاً). */
    fun listSnapshots(): List<java.io.File> =
        snapshotDir.listFiles { f -> f.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()

    /** يسترجع من ملف داخلي. يعيد عدد المتبرعين أو -1. */
    suspend fun importFromFile(file: java.io.File): Int = withContext(Dispatchers.IO) {
        runCatching { importJson(file.readText(Charsets.UTF_8)) }.getOrDefault(-1)
    }
}
