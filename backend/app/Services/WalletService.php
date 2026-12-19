<?php

namespace App\Services;

use App\Models\Wallet;
use App\Models\WalletTransaction;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use RuntimeException;

class WalletService
{
    public function credit(
        int $userId,
        float $amount,
        string $type,
        string $title,
        ?string $channelSlug = null,
        ?string $referenceId = null,
        ?string $idempotencyKey = null
    ): WalletTransaction {
        if ($amount <= 0) {
            throw new RuntimeException('Credit amount must be positive.');
        }
        $key = $idempotencyKey ?: Str::uuid()->toString();

        return DB::transaction(function () use ($userId, $amount, $type, $title, $channelSlug, $referenceId, $key) {
            if ($existing = WalletTransaction::where('idempotency_key', $key)->first()) {
                return $existing;
            }
            $wallet = Wallet::where('user_id', $userId)->lockForUpdate()->firstOrCreate(
                ['user_id' => $userId],
                ['available_balance' => 0, 'pending_balance' => 0, 'total_earnings' => 0, 'today_earnings' => 0, 'total_withdrawn' => 0]
            );
            $wallet->available_balance = bcadd((string)$wallet->available_balance, (string)$amount, 4);
            $wallet->total_earnings = bcadd((string)$wallet->total_earnings, (string)$amount, 4);
            $wallet->today_earnings = bcadd((string)$wallet->today_earnings, (string)$amount, 4);
            $wallet->save();

            return WalletTransaction::create([
                'user_id' => $userId,
                'idempotency_key' => $key,
                'type' => $type,
                'direction' => 'CREDIT',
                'amount' => $amount,
                'balance_after' => $wallet->available_balance,
                'status' => 'COMPLETED',
                'title' => $title,
                'channel_slug' => $channelSlug,
                'reference_id' => $referenceId,
            ]);
        });
    }

    public function debit(
        int $userId,
        float $amount,
        string $type,
        string $title,
        string $status = 'PENDING',
        ?string $referenceId = null,
        ?string $idempotencyKey = null
    ): WalletTransaction {
        if ($amount <= 0) {
            throw new RuntimeException('Debit amount must be positive.');
        }
        $key = $idempotencyKey ?: Str::uuid()->toString();

        return DB::transaction(function () use ($userId, $amount, $type, $title, $status, $referenceId, $key) {
            if ($existing = WalletTransaction::where('idempotency_key', $key)->first()) {
                return $existing;
            }
            $wallet = Wallet::where('user_id', $userId)->lockForUpdate()->firstOrFail();
            if (bccomp((string)$wallet->available_balance, (string)$amount, 4) < 0) {
                throw new RuntimeException('Insufficient available balance.');
            }
            $wallet->available_balance = bcsub((string)$wallet->available_balance, (string)$amount, 4);
            $wallet->total_withdrawn = bcadd((string)$wallet->total_withdrawn, (string)$amount, 4);
            $wallet->save();

            return WalletTransaction::create([
                'user_id' => $userId,
                'idempotency_key' => $key,
                'type' => $type,
                'direction' => 'DEBIT',
                'amount' => $amount,
                'balance_after' => $wallet->available_balance,
                'status' => $status,
                'title' => $title,
                'reference_id' => $referenceId,
            ]);
        });
    }
}
