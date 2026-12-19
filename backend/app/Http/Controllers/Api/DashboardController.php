<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Announcement;
use App\Models\Notification;
use App\Models\Referral;
use App\Models\SupportTicket;
use App\Models\WalletTransaction;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class DashboardController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $user = $request->user()->load(['profile', 'wallet']);
        $today = now()->toDateString();

        $todayEarnings = WalletTransaction::where('user_id', $user->id)
            ->where('direction', 'CREDIT')
            ->where('status', 'COMPLETED')
            ->whereDate('created_at', $today)
            ->sum('amount');

        $pendingEarnings = WalletTransaction::where('user_id', $user->id)
            ->where('direction', 'CREDIT')
            ->where('status', 'PENDING')
            ->sum('amount');

        return response()->json([
            'user' => $user,
            'stats' => [
                'available_balance' => (float) ($user->wallet?->available_balance ?? 0),
                'pending_balance' => (float) $pendingEarnings,
                'today_earnings' => (float) $todayEarnings,
                'total_earnings' => (float) ($user->wallet?->total_earnings ?? 0),
                'total_withdrawn' => (float) ($user->wallet?->total_withdrawn ?? 0),
                'referral_count' => Referral::where('referrer_id', $user->id)->count(),
                'referral_earnings' => (float) Referral::where('referrer_id', $user->id)->sum('commission_amount'),
                'check_in_streak' => (int) $user->check_in_streak,
                'checked_in_today' => $user->last_check_in_date?->toDateString() === $today,
                'unread_notifications' => Notification::where('user_id', $user->id)->where('is_read', false)->count(),
            ],
            'recent_transactions' => WalletTransaction::where('user_id', $user->id)->latest()->limit(10)->get(),
            'announcements' => Announcement::where('active', true)->latest()->limit(5)->get(),
        ]);
    }

    public function announcements(): JsonResponse
    {
        return response()->json([
            'announcements' => Announcement::where('active', true)->latest()->limit(20)->get(),
        ]);
    }

    public function notifications(Request $request): JsonResponse
    {
        return response()->json([
            'notifications' => Notification::where('user_id', $request->user()->id)
                ->latest()
                ->paginate(30),
        ]);
    }

    public function markNotificationRead(Request $request, int $id): JsonResponse
    {
        $notification = Notification::where('user_id', $request->user()->id)->findOrFail($id);
        $notification->update(['is_read' => true]);

        return response()->json(['message' => 'Marked as read.']);
    }

    public function referrals(Request $request): JsonResponse
    {
        $referrals = Referral::with('referredUser:id,name,email,created_at,account_level')
            ->where('referrer_id', $request->user()->id)
            ->latest()
            ->get();

        return response()->json([
            'referral_code' => $request->user()->referral_code,
            'total_referrals' => $referrals->count(),
            'total_commission' => (float) $referrals->sum('commission_amount'),
            'referrals' => $referrals,
        ]);
    }

    public function tickets(Request $request): JsonResponse
    {
        return response()->json([
            'tickets' => SupportTicket::where('user_id', $request->user()->id)->latest()->get(),
        ]);
    }

    public function createTicket(Request $request): JsonResponse
    {
        $data = $request->validate([
            'subject' => ['required', 'string', 'max:140'],
            'message' => ['required', 'string', 'max:2000'],
        ]);

        $ticket = SupportTicket::create([
            'user_id' => $request->user()->id,
            'subject' => $data['subject'],
            'message' => $data['message'],
            'status' => 'OPEN',
        ]);

        return response()->json(['ticket' => $ticket], 201);
    }
}
