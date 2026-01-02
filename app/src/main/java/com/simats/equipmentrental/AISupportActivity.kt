package com.simats.equipmentrental

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

class AISupportActivity : AppCompatActivity() {

    private lateinit var etMessage: EditText
    private lateinit var rvChatMessages: RecyclerView
    private lateinit var llQuickActions: LinearLayout
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_support)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        etMessage = findViewById(R.id.etMessage)
        rvChatMessages = findViewById(R.id.rvChatMessages)
        llQuickActions = findViewById(R.id.llQuickActions)

        setupRecyclerView()
        setupChips()
        setupSendButton()
        
        // Add initial AI greeting
        addAIMessage("Hi! 👋 I'm your AI support assistant. How can I help you today?\n\nYou can tap on the quick actions below or type your question.")
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messages)
        rvChatMessages.apply {
            layoutManager = LinearLayoutManager(this@AISupportActivity)
            adapter = chatAdapter
        }
    }

    private fun setupChips() {
        val chipActions = mapOf(
            R.id.chipBookingIssue to "I'm having a booking issue",
            R.id.chipPaymentProblem to "I'm facing a payment problem",
            R.id.chipEquipmentNotArrived to "My equipment has not arrived",
            R.id.chipCancelBooking to "I want to cancel my booking",
            R.id.chipRefundStatus to "I want to check my refund status"
        )

        chipActions.forEach { (chipId, message) ->
            findViewById<Chip>(chipId).setOnClickListener {
                sendMessage(message)
            }
        }
    }

    private fun setupSendButton() {
        findViewById<ImageView>(R.id.ivSend).setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                sendMessage(message)
            }
        }

        etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                val message = etMessage.text.toString().trim()
                if (message.isNotEmpty()) {
                    sendMessage(message)
                }
                true
            } else false
        }
    }

    private fun sendMessage(message: String) {
        // Hide quick actions after first message
        llQuickActions.visibility = View.GONE
        
        // Add user message
        addUserMessage(message)
        etMessage.text.clear()
        
        // Show typing indicator
        showTypingIndicator()
        
        // Generate AI response after delay (simulating thinking)
        handler.postDelayed({
            hideTypingIndicator()
            val response = generateAIResponse(message)
            addAIMessage(response)
        }, 1000)
    }

    private fun addUserMessage(text: String) {
        messages.add(ChatMessage(text, true, getCurrentTime()))
        chatAdapter.notifyItemInserted(messages.size - 1)
        scrollToBottom()
    }

    private fun addAIMessage(text: String) {
        messages.add(ChatMessage(text, false, getCurrentTime()))
        chatAdapter.notifyItemInserted(messages.size - 1)
        scrollToBottom()
    }

    private fun showTypingIndicator() {
        findViewById<TextView>(R.id.tvStatus).text = "Typing..."
    }

    private fun hideTypingIndicator() {
        findViewById<TextView>(R.id.tvStatus).text = "Online • Avg response: instant"
    }

    private fun scrollToBottom() {
        rvChatMessages.smoothScrollToPosition(messages.size - 1)
    }

    private fun getCurrentTime(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }

    private fun generateAIResponse(userMessage: String): String {
        val lowerMessage = userMessage.lowercase()
        
        return when {
            // Booking issues
            lowerMessage.contains("booking") && (lowerMessage.contains("issue") || lowerMessage.contains("problem")) -> {
                """I'm sorry to hear you're having booking issues. Here are some common solutions:

📋 **Check Booking Status:**
Go to Home → Booking History to view your booking status.

🔄 **If booking failed:**
• Ensure stable internet connection
• Try selecting a different time slot
• Check if equipment is still available

📞 **Still having issues?**
Tap "Raise Support Ticket" below and our team will help you within 24 hours.

Is there anything specific about your booking I can help with?"""
            }
            
            // Payment issues
            lowerMessage.contains("payment") || lowerMessage.contains("pay") || lowerMessage.contains("transaction") -> {
                """I understand you're facing a payment issue. Let me help! 💳

**Common Payment Solutions:**

✅ **Payment Failed:**
• Check if your card has sufficient balance
• Ensure card isn't expired
• Try a different payment method

✅ **Double Charged:**
• Don't worry, duplicate charges are auto-refunded within 5-7 business days
• If not refunded, raise a support ticket with transaction ID

✅ **Payment Pending:**
• Wait 30 minutes for confirmation
• Check your bank SMS/email
• Payment status updates in Booking History

Would you like me to help you raise a support ticket for payment assistance?"""
            }
            
            // Equipment not arrived
            lowerMessage.contains("not arrived") || lowerMessage.contains("didn't come") || lowerMessage.contains("where is") || lowerMessage.contains("late") -> {
                """I apologize for the inconvenience! 🚜

**If equipment hasn't arrived:**

📍 **Check Expected Time:**
Verify the scheduled time in your booking details.

📞 **Contact Operator:**
The operator's contact is in your booking confirmation.

⏰ **If 30+ mins late:**
1. Call the operator directly
2. If unreachable, we'll arrange alternative equipment
3. You're eligible for a partial refund for delays

🎫 **For immediate assistance:**
Raise a support ticket and we'll contact you within 15 minutes.

What's your booking ID? I can check the status for you."""
            }
            
            // Cancel booking
            lowerMessage.contains("cancel") -> {
                """I can help you with cancellation! 🔄

**Cancellation Policy:**

✅ **Free Cancellation:**
• More than 24 hours before booking: Full refund
• 12-24 hours before: 75% refund

⚠️ **Partial Refund:**
• 6-12 hours before: 50% refund
• Less than 6 hours: 25% refund

**How to Cancel:**
1. Go to Home → Booking History
2. Select your booking
3. Tap "Cancel Booking"
4. Confirm cancellation

Refund will be processed to your original payment method within 5-7 business days.

Would you like me to guide you through the cancellation process?"""
            }
            
            // Refund status
            lowerMessage.contains("refund") -> {
                """Let me help you with your refund query! 💰

**Refund Timeline:**
• UPI: 1-3 business days
• Debit/Credit Card: 5-7 business days
• Net Banking: 5-7 business days

**Check Refund Status:**
1. Go to Profile → My Transactions
2. Find the cancelled booking
3. View refund status

**If refund is delayed:**
• Check with your bank first
• If not received after 10 days, raise a support ticket with:
  - Booking ID
  - Transaction ID
  - Bank statement screenshot

Need me to check your refund status?"""
            }
            
            // Operator issues
            lowerMessage.contains("operator") -> {
                """I can help with operator-related queries! 👨‍🌾

**Operator Issues:**

👤 **Change Operator:**
Contact support to request a different operator before booking starts.

⭐ **Rate Operator:**
After booking completion, you can rate and review in Booking History.

📞 **Operator Not Responding:**
1. Try calling again after 10 minutes
2. If still unreachable, we'll assign a backup operator
3. Raise support ticket for urgent assistance

**Report Operator:**
For serious issues, raise a support ticket with details. We take all reports seriously.

What specific help do you need with the operator?"""
            }
            
            // Equipment issues
            lowerMessage.contains("equipment") && (lowerMessage.contains("damage") || lowerMessage.contains("broken") || lowerMessage.contains("not working")) -> {
                """I'm sorry about the equipment issue! 🔧

**If equipment is damaged/not working:**

⚠️ **Immediate Steps:**
1. Do NOT use damaged equipment
2. Take photos/videos as evidence
3. Contact the operator immediately

📋 **Report the Issue:**
1. Go to Booking Details
2. Tap "Report Issue"
3. Upload photos and describe the problem

💰 **Your Rights:**
• Full refund if equipment is unusable
• Replacement equipment if available
• No charges for reported issues

🎫 Raise a support ticket now and we'll prioritize your case.

Can you describe what's wrong with the equipment?"""
            }
            
            // Greeting
            lowerMessage.contains("hi") || lowerMessage.contains("hello") || lowerMessage.contains("hey") -> {
                """Hello! 👋 Welcome to Equipment Rental support!

I'm here to help you with:
• 📋 Booking issues
• 💳 Payment problems
• 🚜 Equipment queries
• 🔄 Cancellations & refunds
• 👨‍🌾 Operator concerns

What can I assist you with today?"""
            }
            
            // Thank you
            lowerMessage.contains("thank") || lowerMessage.contains("thanks") -> {
                """You're welcome! 😊

Is there anything else I can help you with?

If your issue is resolved, don't forget to rate your experience. Your feedback helps us improve!

Have a great day! 🌟"""
            }
            
            // Pricing/Cost
            lowerMessage.contains("price") || lowerMessage.contains("cost") || lowerMessage.contains("rate") || lowerMessage.contains("charge") -> {
                """Here's how our pricing works! 💰

**Equipment Rental Prices:**
• Prices vary by equipment type and duration
• Hourly and daily rates available
• See prices on each equipment page

**What's Included:**
✅ Equipment rental
✅ Fuel (in most cases)
✅ Trained operator
✅ Basic insurance

**Additional Charges:**
• Extended hours: Prorated extra
• Operator overtime: ₹200/hour
• Cancellation fees (if applicable)

Browse equipment to see exact pricing. Need help finding specific equipment?"""
            }
            
            // Default response
            else -> {
                """Thanks for reaching out! 🤝

I'm processing your query. Here's what I can help with:

• 📋 **Booking Help** - Issues with bookings
• 💳 **Payments** - Transaction problems
• 🚜 **Equipment** - Availability, specifications
• 🔄 **Cancellations** - Refund policies
• 👨‍🌾 **Operators** - Operator-related queries

Could you provide more details about your issue? Or tap on one of the quick actions for common solutions.

🎫 For complex issues, raise a support ticket and our team will contact you within 2 hours."""
            }
        }
    }
}

// Data class for chat messages
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val time: String
)

// Adapter for chat messages
class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val llMessageContainer: LinearLayout = view.findViewById(R.id.llMessageContainer)
        val cardMessage: MaterialCardView = view.findViewById(R.id.cardMessage)
        val tvMessage: TextView = view.findViewById(R.id.tvMessage)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]
        
        holder.tvMessage.text = message.text
        holder.tvTime.text = message.time

        val layoutParams = holder.cardMessage.layoutParams as LinearLayout.LayoutParams
        
        if (message.isUser) {
            // User message - right aligned, green background
            layoutParams.gravity = android.view.Gravity.END
            layoutParams.marginStart = 60.dpToPx(holder.itemView.context)
            layoutParams.marginEnd = 0
            holder.cardMessage.setCardBackgroundColor(0xFF16A34A.toInt())
            holder.tvMessage.setTextColor(0xFFFFFFFF.toInt())
            holder.tvTime.layoutParams = (holder.tvTime.layoutParams as LinearLayout.LayoutParams).apply {
                gravity = android.view.Gravity.END
            }
        } else {
            // AI message - left aligned, gray background
            layoutParams.gravity = android.view.Gravity.START
            layoutParams.marginStart = 0
            layoutParams.marginEnd = 60.dpToPx(holder.itemView.context)
            holder.cardMessage.setCardBackgroundColor(0xFFF3F4F6.toInt())
            holder.tvMessage.setTextColor(0xFF111827.toInt())
            holder.tvTime.layoutParams = (holder.tvTime.layoutParams as LinearLayout.LayoutParams).apply {
                gravity = android.view.Gravity.START
            }
        }
        
        holder.cardMessage.layoutParams = layoutParams
    }

    override fun getItemCount() = messages.size
    
    private fun Int.dpToPx(context: android.content.Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
}
