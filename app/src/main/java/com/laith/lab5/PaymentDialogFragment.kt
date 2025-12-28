package com.laith.lab5

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment

/**
 * Dialog for entering card details and confirming payment.
 * Caller should open with PaymentDialogFragment.newInstance(amount) and listen by passing a lambda.
 */
class PaymentDialogFragment : DialogFragment() {

    private var amount: Double = 0.0
    private var onPaymentComplete: (() -> Unit)? = null

    companion object {
        private const val ARG_AMOUNT = "arg_amount"
        fun newInstance(amount: Double, onComplete: (() -> Unit)? = null): PaymentDialogFragment {
            val f = PaymentDialogFragment()
            val b = Bundle()
            b.putDouble(ARG_AMOUNT, amount)
            f.arguments = b
            f.onPaymentComplete = onComplete
            return f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        amount = arguments?.getDouble(ARG_AMOUNT, 0.0) ?: 0.0
        setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_Dialog_NoActionBar_MinWidth)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        return dialog
    }

    override fun onStart() {
        super.onStart()
        // make dialog full width (wrap vertically)
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val v = inflater.inflate(R.layout.dialog_payment, container, false)

        val etCard = v.findViewById<EditText>(R.id.etCardNumber)
        val etExpiry = v.findViewById<EditText>(R.id.etExpiry)
        val etCvv = v.findViewById<EditText>(R.id.etCvv)
        val tvAmount = v.findViewById<TextView>(R.id.tvAmount) // تأكد أن هذا id موجود في layout
        val btnPay = v.findViewById<Button>(R.id.btnPay)
        val btnCancel = v.findViewById<Button>(R.id.btnCancel)

        // show amount (format)
        tvAmount?.text = getString(R.string.payment_amount_format, amount)

        // simple formatting for expiry: insert slash when user types 3+ digits
        etExpiry.addTextChangedListener(object : TextWatcher {
            var selfChange = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (selfChange) return
                val text = s?.toString() ?: ""
                val digits = text.replace("[^\\d]".toRegex(), "")
                if (digits.length >= 3) {
                    val mm = digits.substring(0, 2)
                    val yy = digits.substring(2, Math.min(4, digits.length))
                    selfChange = true
                    etExpiry.setText(if (yy.isEmpty()) mm else "$mm/$yy")
                    etExpiry.setSelection(etExpiry.text?.length ?: 0)
                    selfChange = false
                }
            }
        })

        btnCancel.setOnClickListener { dismiss() }

        btnPay.setOnClickListener {
            val card = etCard.text.toString().trim().replace(" ", "")
            val expiry = etExpiry.text.toString().trim()
            val cvv = etCvv.text.toString().trim()

            // validation
            if (!isValidCardNumber(card)) {
                Toast.makeText(requireContext(), getString(R.string.invalid_card_number), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isValidExpiry(expiry)) {
                Toast.makeText(requireContext(), getString(R.string.invalid_expiry), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isValidCvv(cvv)) {
                Toast.makeText(requireContext(), getString(R.string.invalid_cvv), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // simulate payment processing (UI feedback)
            btnPay.isEnabled = false
            btnPay.text = getString(R.string.pay_processing)

            // بعد "نجاح" الدفع: ننشئ Order ونضيفه للتاريخ عبر checkoutAndCreateOrder()
            view?.postDelayed({
                try {
                    val order = CartRepository.checkoutAndCreateOrder()
                    Toast.makeText(requireContext(), getString(R.string.payment_successful) + " (Order #" + order.id + ")", Toast.LENGTH_LONG).show()
                    onPaymentComplete?.invoke()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Payment succeeded but failed to save order", Toast.LENGTH_LONG).show()
                } finally {
                    dismiss()
                }
            }, 900L)
        }

        return v
    }

    // Simple Luhn check (returns true for 13-19 digit numbers that pass Luhn)
    private fun isValidCardNumber(number: String): Boolean {
        if (number.length < 12 || number.length > 19) return false
        return try {
            var sum = 0
            var alternate = false
            for (i in number.length - 1 downTo 0) {
                var n = Integer.parseInt(number.substring(i, i + 1))
                if (alternate) {
                    n *= 2
                    if (n > 9) n = (n % 10) + 1
                }
                sum += n
                alternate = !alternate
            }
            sum % 10 == 0
        } catch (e: Exception) {
            false
        }
    }

    // expiry expected format "MM/YY"
    private fun isValidExpiry(expiry: String): Boolean {
        // split on slash or whitespace (one or more)
        val parts = expiry.split(Regex("[/\\s]+")).map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.isEmpty()) return false

        // remove non-digits and expect exactly 4 digits: MMYY
        val maybe = expiry.replace("[^\\d]".toRegex(), "")
        if (maybe.length != 4) return false

        val mm = maybe.substring(0, 2).toIntOrNull() ?: return false
        val yy = maybe.substring(2, 4).toIntOrNull() ?: return false
        if (mm < 1 || mm > 12) return false

        // basic expiry check (not expired this century)
        val current = java.util.Calendar.getInstance()
        val curYear = current.get(java.util.Calendar.YEAR) % 100
        val curMonth = current.get(java.util.Calendar.MONTH) + 1
        if (yy < curYear) return false
        if (yy == curYear && mm < curMonth) return false

        return true
    }

    private fun isValidCvv(cvv: String): Boolean {
        return cvv.length in 3..4 && cvv.all { it.isDigit() }
    }
}
