<?php

namespace App\Http\Controllers\Web\Admin;

use App\Http\Controllers\Controller;
use App\Models\AdminSetting;
use App\Models\Announcement;
use App\Models\AuditLog;
use App\Models\Deposit;
use App\Models\EarningChannel;
use App\Models\JobSubmission;
use App\Models\MicroJob;
use App\Models\Notification;
use App\Models\PaymentMethod;
use App\Models\Post;
use App\Models\PtcAd;
use App\Models\ShortLink;
use App\Models\Story;
use App\Models\SupportTicket;
use App\Models\Survey;
use App\Models\User;
use App\Models\Wallet;
use App\Models\WalletTransaction;
use App\Models\Withdrawal;
use App\Services\WalletService;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;
use Illuminate\View\View;

class AdminDashboardController extends Controller
{
    public function __construct(private WalletService $walletService) {}

    public function index(): View
    {
        $today = now()->toDateString();
        return view('admin.dashboard', [
            'stats' => [
                'total_users' => User::count(),
                'active_users' => User::where('status', 'ACTIVE')->count(),
                'banned_users' => User::whereIn('status', ['SUSPENDED', 'BANNED'])->count(),
                'total_deposits' => (float) Deposit::where('status', 'APPROVED')->sum('amount'),
                'total_withdrawals' => (float) Withdrawal::where('status', 'APPROVED')->sum('amount'),
                'pending_withdrawals' => Withdrawal::where('status', 'PENDING')->count(),
                'pending_deposits' => Deposit::where('status', 'PENDING')->count(),
                'total_user_earnings' => (float) Wallet::sum('total_earnings'),
                'today_registrations' => User::whereDate('created_at', $today)->count(),
                'today_transactions' => WalletTransaction::whereDate('created_at', $today)->count(),
                'pending_submissions' => JobSubmission::where('status', 'PENDING')->count(),
                'open_tickets' => SupportTicket::where('status', 'OPEN')->count(),
            ],
            'recentUsers' => User::with('wallet')->latest()->limit(6)->get(),
            'recentLogs' => AuditLog::with('actor:id,name')->latest()->limit(8)->get(),
        ]);
    }

    public function users(): View
    {
        return view('admin.users', [
            'users' => User::with(['wallet', 'profile'])->latest()->paginate(25),
        ]);
    }

    public function toggleUserStatus(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate(['status' => ['required', 'in:ACTIVE,SUSPENDED,BANNED']]);
        $user = User::findOrFail($id);
        $user->update(['status' => $data['status']]);
        AuditLog::record(Auth::id(), 'USER_STATUS_CHANGE', "User #{$user->id} -> {$data['status']}");
        return back()->with('status', "User status updated to {$data['status']}.");
    }

    public function adjustBalance(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate([
            'direction' => ['required', 'in:CREDIT,DEBIT'],
            'amount' => ['required', 'numeric', 'min:0.01'],
            'reason' => ['required', 'string', 'max:160'],
        ]);

        if ($data['direction'] === 'CREDIT') {
            $this->walletService->credit($id, (float) $data['amount'], 'ADMIN_ADJUSTMENT', $data['reason']);
        } else {
            $this->walletService->debit($id, (float) $data['amount'], 'ADMIN_ADJUSTMENT', $data['reason'], 'COMPLETED');
        }

        AuditLog::record(Auth::id(), 'ADMIN_BALANCE_ADJUST', "User #{$id} {$data['direction']} \${$data['amount']}: {$data['reason']}");
        return back()->with('status', 'Balance adjusted and recorded in ledger.');
    }

    public function channels(): View
    {
        return view('admin.channels', ['channels' => EarningChannel::orderBy('sort_order')->get()]);
    }

    public function updateChannel(Request $request, int $id): RedirectResponse
    {
        $channel = EarningChannel::findOrFail($id);
        $data = $request->validate([
            'title' => ['required', 'string', 'max:80'],
            'reward_amount' => ['required', 'numeric', 'min:0'],
            'daily_limit' => ['required', 'integer', 'min:1'],
            'min_level' => ['required', 'integer', 'min:1'],
            'enabled' => ['nullable', 'boolean'],
            'requires_approval' => ['nullable', 'boolean'],
        ]);

        $channel->update([
            'title' => $data['title'],
            'reward_amount' => $data['reward_amount'],
            'daily_limit' => $data['daily_limit'],
            'min_level' => $data['min_level'],
            'enabled' => $request->boolean('enabled'),
            'requires_approval' => $request->boolean('requires_approval'),
        ]);

        AuditLog::record(Auth::id(), 'CHANNEL_UPDATED', "Updated {$channel->slug}");
        return back()->with('status', "Channel '{$channel->title}' saved.");
    }

    public function jobs(): View
    {
        return view('admin.jobs', [
            'jobs' => MicroJob::latest()->get(),
            'submissions' => JobSubmission::with(['user:id,name,email', 'microJob:id,title'])->latest()->paginate(20),
        ]);
    }

    public function storeJob(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:140'],
            'category' => ['required', 'string', 'max:60'],
            'description' => ['required', 'string'],
            'instructions' => ['required', 'string'],
            'reward_amount' => ['required', 'numeric', 'min:0.01'],
            'daily_limit' => ['required', 'integer', 'min:1'],
            'remaining_slots' => ['required', 'integer', 'min:1'],
        ]);

        MicroJob::create(array_merge($data, ['enabled' => true]));
        AuditLog::record(Auth::id(), 'JOB_CREATED', $data['title']);
        return back()->with('status', 'Micro job created.');
    }

    public function deleteJob(int $id): RedirectResponse
    {
        MicroJob::findOrFail($id)->delete();
        AuditLog::record(Auth::id(), 'JOB_DELETED', "Deleted job #{$id}");
        return back()->with('status', 'Micro job deleted.');
    }

    public function reviewSubmission(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate([
            'decision' => ['required', 'in:APPROVED,REJECTED'],
            'admin_note' => ['nullable', 'string', 'max:300'],
        ]);

        DB::transaction(function () use ($id, $data) {
            $sub = JobSubmission::lockForUpdate()->findOrFail($id);
            if ($sub->status !== 'PENDING') {
                return;
            }
            $sub->update(['status' => $data['decision'], 'admin_note' => $data['admin_note'] ?? null]);

            if ($data['decision'] === 'APPROVED') {
                $this->walletService->credit(
                    $sub->user_id,
                    (float) $sub->reward_amount,
                    'MICRO_JOB',
                    "Micro Job Approved: #{$sub->micro_job_id}",
                    'micro_jobs',
                    (string) $sub->id,
                    "job_sub_{$sub->id}"
                );
                $sub->microJob?->decrement('remaining_slots');
            }
        });

        AuditLog::record(Auth::id(), 'SUBMISSION_REVIEW', "Submission #{$id} -> {$data['decision']}");
        return back()->with('status', "Submission {$data['decision']}.");
    }

    public function ptc(): View
    {
        return view('admin.ptc', ['ads' => PtcAd::latest()->get()]);
    }

    public function storePtc(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:140'],
            'advertiser_name' => ['required', 'string', 'max:80'],
            'description' => ['required', 'string'],
            'target_url' => ['required', 'url'],
            'duration_seconds' => ['required', 'integer', 'min:5'],
            'reward_amount' => ['required', 'numeric', 'min:0.005'],
        ]);
        PtcAd::create(array_merge($data, ['status' => 'ACTIVE', 'daily_limit' => 1]));
        AuditLog::record(Auth::id(), 'PTC_CREATED', $data['title']);
        return back()->with('status', 'PTC advertisement created.');
    }

    public function shortLinks(): View
    {
        return view('admin.short-links', ['links' => ShortLink::latest()->get()]);
    }

    public function storeShortLink(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:120'],
            'publisher' => ['required', 'string', 'max:80'],
            'destination_url' => ['required', 'url'],
            'reward_amount' => ['required', 'numeric', 'min:0.005'],
            'daily_limit' => ['required', 'integer', 'min:1'],
        ]);
        ShortLink::create(array_merge($data, ['enabled' => true]));
        AuditLog::record(Auth::id(), 'SHORTLINK_CREATED', $data['title']);
        return back()->with('status', 'Short link created.');
    }

    public function surveys(): View
    {
        return view('admin.surveys', ['surveys' => Survey::latest()->get()]);
    }

    public function storeSurvey(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:140'],
            'topic' => ['required', 'string', 'max:60'],
            'estimated_minutes' => ['required', 'integer', 'min:1'],
            'reward_amount' => ['required', 'numeric', 'min:0.05'],
            'question_prompt' => ['required', 'string', 'max:300'],
        ]);
        Survey::create([
            'title' => $data['title'],
            'topic' => $data['topic'],
            'estimated_minutes' => $data['estimated_minutes'],
            'min_level' => 1,
            'reward_amount' => $data['reward_amount'],
            'questions' => [['prompt' => $data['question_prompt'], 'options' => ['Very Satisfied', 'Satisfied', 'Neutral', 'Needs Work']]],
            'enabled' => true,
        ]);
        AuditLog::record(Auth::id(), 'SURVEY_CREATED', $data['title']);
        return back()->with('status', 'Survey created.');
    }

    public function social(): View
    {
        return view('admin.social', [
            'posts' => Post::with('user:id,name')->latest()->paginate(20),
            'stories' => Story::with('user:id,name')->latest()->limit(30)->get(),
        ]);
    }

    public function deletePost(int $id): RedirectResponse
    {
        $post = Post::with('media')->findOrFail($id);
        foreach ($post->media as $m) {
            Storage::disk('public')->delete($m->storage_path);
        }
        $post->delete();
        AuditLog::record(Auth::id(), 'POST_MODERATED', "Deleted post #{$id}");
        return back()->with('status', 'Post removed.');
    }

    public function deleteStory(int $id): RedirectResponse
    {
        $story = Story::findOrFail($id);
        if ($story->storage_path) {
            Storage::disk('public')->delete($story->storage_path);
        }
        $story->delete();
        AuditLog::record(Auth::id(), 'STORY_MODERATED', "Deleted story #{$id}");
        return back()->with('status', 'Story removed.');
    }

    public function wallet(): View
    {
        return view('admin.wallet', [
            'deposits' => Deposit::with(['user:id,name,email', 'paymentMethod'])->latest()->paginate(20),
            'withdrawals' => Withdrawal::with(['user:id,name,email', 'paymentMethod'])->latest()->paginate(20),
        ]);
    }

    public function reviewDeposit(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate([
            'decision' => ['required', 'in:APPROVED,REJECTED'],
            'admin_note' => ['nullable', 'string', 'max:300'],
        ]);

        DB::transaction(function () use ($id, $data) {
            $deposit = Deposit::lockForUpdate()->findOrFail($id);
            if ($deposit->status !== 'PENDING') {
                return;
            }
            $deposit->update(['status' => $data['decision'], 'admin_note' => $data['admin_note'] ?? null, 'reviewed_at' => now()]);
            if ($data['decision'] === 'APPROVED') {
                $this->walletService->credit(
                    $deposit->user_id,
                    (float) $deposit->amount,
                    'DEPOSIT',
                    "Deposit Approved ({$deposit->tx_reference})",
                    null,
                    (string) $deposit->id,
                    "dep_{$deposit->id}"
                );
            }
        });

        AuditLog::record(Auth::id(), 'DEPOSIT_REVIEW', "Deposit #{$id} -> {$data['decision']}");
        return back()->with('status', "Deposit {$data['decision']}.");
    }

    public function reviewWithdrawal(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate([
            'decision' => ['required', 'in:APPROVED,REJECTED'],
            'payout_tx_reference' => ['nullable', 'string', 'max:160'],
            'admin_note' => ['nullable', 'string', 'max:300'],
        ]);

        DB::transaction(function () use ($id, $data) {
            $wd = Withdrawal::lockForUpdate()->findOrFail($id);
            if ($wd->status !== 'PENDING') {
                return;
            }
            $wd->update([
                'status' => $data['decision'],
                'payout_tx_reference' => $data['payout_tx_reference'] ?? null,
                'admin_note' => $data['admin_note'] ?? null,
                'reviewed_at' => now(),
            ]);

            if ($data['decision'] === 'REJECTED') {
                $this->walletService->credit(
                    $wd->user_id,
                    (float) $wd->amount,
                    'WITHDRAWAL_REFUND',
                    "Refund for rejected withdrawal #{$wd->id}",
                    null,
                    (string) $wd->id,
                    "wd_refund_{$wd->id}"
                );
            }
            WalletTransaction::where('idempotency_key', "wd_{$wd->id}")
                ->update(['status' => $data['decision'] === 'APPROVED' ? 'COMPLETED' : 'REJECTED']);
        });

        AuditLog::record(Auth::id(), 'WITHDRAWAL_REVIEW', "Withdrawal #{$id} -> {$data['decision']}");
        return back()->with('status', "Withdrawal {$data['decision']}.");
    }

    public function payments(): View
    {
        return view('admin.payments', ['methods' => PaymentMethod::all()]);
    }

    public function updatePayment(Request $request, int $id): RedirectResponse
    {
        $method = PaymentMethod::findOrFail($id);
        $data = $request->validate([
            'min_deposit' => ['required', 'numeric', 'min:0'],
            'max_deposit' => ['required', 'numeric', 'min:1'],
            'min_withdraw' => ['required', 'numeric', 'min:0'],
            'max_withdraw' => ['required', 'numeric', 'min:1'],
            'instructions' => ['nullable', 'string', 'max:500'],
        ]);
        $method->update(array_merge($data, ['enabled' => $request->boolean('enabled')]));
        AuditLog::record(Auth::id(), 'PAYMENT_METHOD_UPDATE', "Updated {$method->slug}");
        return back()->with('status', "{$method->name} settings saved.");
    }

    public function settings(): View
    {
        return view('admin.settings', ['settings' => AdminSetting::all()->pluck('value', 'key')]);
    }

    public function updateSettings(Request $request): RedirectResponse
    {
        $keys = ['site_name', 'site_theme_primary', 'referral_commission', 'maintenance_mode', 'app_version'];
        foreach ($keys as $key) {
            if ($request->has($key)) {
                AdminSetting::setValue($key, (string) $request->input($key));
            }
        }
        AuditLog::record(Auth::id(), 'SETTINGS_UPDATED', 'Platform configuration saved');
        return back()->with('status', 'Settings saved.');
    }

    public function announcements(): View
    {
        return view('admin.announcements', ['announcements' => Announcement::latest()->get()]);
    }

    public function storeAnnouncement(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'title' => ['required', 'string', 'max:120'],
            'message' => ['required', 'string', 'max:400'],
            'badge' => ['required', 'string', 'max:24'],
        ]);
        Announcement::create(array_merge($data, ['active' => true]));
        AuditLog::record(Auth::id(), 'ANNOUNCEMENT_POSTED', $data['title']);
        return back()->with('status', 'Announcement published.');
    }

    public function tickets(): View
    {
        return view('admin.tickets', ['tickets' => SupportTicket::with('user:id,name,email')->latest()->get()]);
    }

    public function replyTicket(Request $request, int $id): RedirectResponse
    {
        $data = $request->validate([
            'admin_reply' => ['required', 'string', 'max:2000'],
            'status' => ['required', 'in:ANSWERED,CLOSED'],
        ]);
        $ticket = SupportTicket::findOrFail($id);
        $ticket->update($data);
        Notification::create([
            'user_id' => $ticket->user_id,
            'title' => 'Support Ticket Reply',
            'body' => "Admin replied to '{$ticket->subject}'.",
        ]);
        AuditLog::record(Auth::id(), 'TICKET_REPLY', "Replied to ticket #{$ticket->id}");
        return back()->with('status', 'Reply sent.');
    }

    public function auditLogs(): View
    {
        return view('admin.audit-logs', ['logs' => AuditLog::with('actor:id,name,email')->latest()->paginate(40)]);
    }
}
