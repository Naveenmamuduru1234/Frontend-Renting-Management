package com.simats.equipmentrental

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WalletActivity : AppCompatActivity() {

    private lateinit var tvBalance: TextView
    private lateinit var rvTransactions: RecyclerView
    private lateinit var llEmptyState: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        initViews()
        loadWallet()
        loadTransactions()
    }

    private fun initViews() {
        tvBalance = findViewById(R.id.tvBalance)
        rvTransactions = findViewById(R.id.rvTransactions)
        llEmptyState = findViewById(R.id.llEmptyState)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        findViewById<LinearLayout>(R.id.llAddMoney).setOnClickListener {
            Toast.makeText(this, "Add money feature coming soon", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.llWithdraw).setOnClickListener {
            Toast.makeText(this, "Withdraw feature coming soon", Toast.LENGTH_SHORT).show()
        }

        rvTransactions.layoutManager = LinearLayoutManager(this)
    }

    private fun loadWallet() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) return

        ApiClient.apiService.getWallet(userId).enqueue(object : Callback<WalletResponse> {
            override fun onResponse(
                call: Call<WalletResponse>,
                response: Response<WalletResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    res.data?.let { data ->
                        tvBalance.text = "₹${String.format("%,.2f", data.balance)}"
                    }
                }
            }

            override fun onFailure(call: Call<WalletResponse>, t: Throwable) {
                // Silent failure
            }
        })
    }

    private fun loadTransactions() {
        val sharedPref = getSharedPreferences("EquipmentRentalPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) return

        ApiClient.apiService.getTransactions(userId).enqueue(object : Callback<TransactionListResponse> {
            override fun onResponse(
                call: Call<TransactionListResponse>,
                response: Response<TransactionListResponse>
            ) {
                val res = response.body()
                if (response.isSuccessful && res?.status == "success") {
                    res.data?.let { transactions ->
                        if (transactions.isNotEmpty()) {
                            rvTransactions.visibility = View.VISIBLE
                            llEmptyState.visibility = View.GONE
                            rvTransactions.adapter = TransactionAdapter(transactions)
                        } else {
                            rvTransactions.visibility = View.GONE
                            llEmptyState.visibility = View.VISIBLE
                        }
                    }
                } else {
                    rvTransactions.visibility = View.GONE
                    llEmptyState.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<TransactionListResponse>, t: Throwable) {
                rvTransactions.visibility = View.GONE
                llEmptyState.visibility = View.VISIBLE
            }
        })
    }
}

class TransactionAdapter(private val items: List<TransactionData>) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvDescription.text = item.description ?: "Transaction"
        holder.tvDate.text = formatDate(item.created_at ?: "")

        if (item.type == "credit") {
            holder.tvAmount.text = "+₹${String.format("%,.2f", item.amount)}"
            holder.tvAmount.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
            holder.ivIcon.setImageResource(R.drawable.ic_arrow_down)
        } else {
            holder.tvAmount.text = "-₹${String.format("%,.2f", item.amount)}"
            holder.tvAmount.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
            holder.ivIcon.setImageResource(R.drawable.ic_arrow)
        }
    }

    override fun getItemCount() = items.size

    private fun formatDate(dateStr: String): String {
        return try {
            val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            val outputFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }
}
