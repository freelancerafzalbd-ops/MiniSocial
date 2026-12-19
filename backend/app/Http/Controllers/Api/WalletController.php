<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Deposit;
use App\Models\PaymentMethod;
use App\Models\WalletTransaction;
use App\Models\Withdrawal;
use App\Services\WalletService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use RuntimeException;

class WalletController extends Controller
{
    public function __construct(private WalletService $walletService) {}

    public function paymentMethods(): JsonResponse
    {
        return response()->json([
            'methods' => PaymentMethod::where('enabled', true)->get(),
        ]);
    }

    public function summary(Request $request): JsonResponse
    {
        $wallet = $request->user()->wallet;
        return response()->json([
            'available_balance' => (float) ($wallet?->available_balance ?? 0),
            'pending_balance' => (float) ($wallet?->pending_balance ?? 0),
            'total_earnings' => (float) ($wallet?->total_earnings ?? 0),
            'today_earnings' => (float) ($wallet?->today_earnings ?? 0),
            'total_withdrawn' => (float) ($wallet?->total_withdrawn ?? 0),
            'methods' => PaymentMethod::where('enabled', true)->get(),
        ]);
    }

    public function transactions(Request $request): JsonResponse
    {
        return response()->json([
            'transactions' => WalletTransaction::where('user_id', $request->user()->id)
                ->latest()
                ->paginate(30),
        ]);
    }

    public function deposits(Request $request): JsonResponse
    {
        return response()->json([
            'deposits' => Deposit::with('paymentMethod:id,name,slug')
                ->where('user_id', $request->user()->id)
                ->latest()
                ->get(),
        ]);
    }

    public function requestDeposit(Request $request): JsonResponse
    {
        $data = $request->validate([
            'payment_method_id' => ['required', 'exists:payment_methods,id'],
            'amount' => ['required', 'numeric', 'min:0.5'],
            'sender_account' => ['required', 'string', 'max:160'],
            'tx_reference' => ['required', 'string', 'max:160', 'unique:deposits,tx_reference'],
            'proof_image' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:4096'],
        ]);

        $method = PaymentMethod::where('enabled', true)->findOrFail($data['payment_method_id']);
        if ($data['amount'] < $method->min_deposit || $data['amount'] > $method->max_deposit) {
            return response()->json([
                'message' => "Amount must be between \${$method->min_deposit} and \${$method->max_deposit}.",
            ], 422);
        }

        $proofPath = $request->hasFile('proof_image')
            ? $request->file('proof_image')->store('deposits', 'public')
            : null;

        $deposit = Deposit::create([
            'user_id' => $request->user()->id,
            'payment_method_id' => $method->id,
            'amount' => $data['amount'],
            'sender_account' => $data['sender_account'],
            'tx_reference' => $data['tx_reference'],
            'proof_path' => $proofPath,
            'status' => 'PENDING',
        ]);

        return response()->json(['deposit' => $deposit], 201);
    }

    public function withdrawals(Request $request): JsonResponse
    {
        return response()->json([
            'withdrawals' => Withdrawal::with('paymentMethod:id,name,slug')
                ->where('user_id', $request->user()->id)
                ->latest()
                ->get(),
        ]);
    }

    public function requestWithdrawal(Request $request): JsonResponse
    {
        $data = $request->validate([
            'payment_method_id' => ['required', 'exists:payment_methods,id'],
            'amount' => ['required', 'numeric', 'min:0.5'],
            'destination_account' => ['required', 'string', 'max:160'],
        ]);

        $method = PaymentMethod::where('enabled', true)->findOrFail($data['payment_method_id']);
        if ($data['amount'] < $method->min_withdraw || $data['amount'] > $method->max_withdraw) {
            return response()->json([
                'message' => "Amount must be between \${$method->min_withdraw} and \${$method->max_withdraw}.",
            ], 422);
        }

        try {
            $withdrawal = DB::transaction(function () use ($request, $method, $data) {
                $withdrawal = Withdrawal::create([
                    'user_id' => $request->user()->id,
                    'payment_method_id' => $method->id,
                    'amount' => $data['amount'],
                    'destination_account' => $data['destination_account'],
                    'status' => 'PENDING',
                ]);

                $this->walletService->debit(
                    $request->user()->id,
                    (float) $data['amount'],
                    'WITHDRAWAL',
                    "Withdrawal via {$method->name}",
                    'PENDING',
                    (string) $withdrawal->id,
                    "wd_{$withdrawal->id}"
                );

                return $withdrawal;
            });

            return response()->json(['withdrawal' => $withdrawal], 201);
        } catch (RuntimeException $e) {
            return response()->json(['message' => $e->getMessage()], 422);
        }
    }
}
