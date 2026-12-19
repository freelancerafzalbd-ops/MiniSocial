<?php

namespace App\Http\Controllers\Web\Admin;

use App\Http\Controllers\Controller;
use App\Models\AuditLog;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\View\View;

class AdminAuthController extends Controller
{
    public function showLogin(): View|RedirectResponse
    {
        if (Auth::check() && Auth::user()->isAdmin()) {
            return redirect()->route('admin.dashboard');
        }
        return view('admin.login');
    }

    public function login(Request $request): RedirectResponse
    {
        $credentials = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);

        if (!Auth::attempt($credentials)) {
            return back()->withErrors(['email' => 'Invalid administrator credentials.'])->onlyInput('email');
        }

        $user = Auth::user();
        if (!$user->isAdmin() || $user->status !== 'ACTIVE') {
            Auth::logout();
            return back()->withErrors(['email' => 'Administrator privileges are required.']);
        }

        $request->session()->regenerate();
        AuditLog::record($user->id, 'ADMIN_LOGIN', 'Super Admin panel sign-in');

        return redirect()->route('admin.dashboard');
    }

    public function logout(Request $request): RedirectResponse
    {
        AuditLog::record(Auth::id(), 'ADMIN_LOGOUT', 'Super Admin panel sign-out');
        Auth::logout();
        $request->session()->invalidate();
        $request->session()->regenerateToken();

        return redirect()->route('admin.login');
    }
}
