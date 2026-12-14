import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { authApi } from '../../api/authApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { KeyRound, User as UserIcon } from 'lucide-react';
import toast from 'react-hot-toast';

export const UserProfilePage: React.FC = () => {
  const { user, setUser } = useAuth();
  const [fullName, setFullName] = useState(user?.fullName || '');
  const [mobileNumber, setMobileNumber] = useState(user?.mobileNumber || '');
  const [savingProfile, setSavingProfile] = useState(false);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [changingPwd, setChangingPwd] = useState(false);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      const updated = await authApi.updateProfile({ fullName, mobileNumber });
      setUser(updated);
      toast.success('Profile updated');
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to update profile'));
    } finally {
      setSavingProfile(false);
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setChangingPwd(true);
    try {
      await authApi.changePassword({ currentPassword, newPassword, confirmPassword });
      toast.success('Password changed successfully');
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Failed to change password'));
    } finally {
      setChangingPwd(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div>
        <h1 className="text-3xl font-extrabold text-white">Account Profile</h1>
        <p className="text-sm text-slate-400 mt-1">Manage your personal details and password</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <form
          onSubmit={handleSaveProfile}
          className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4"
        >
          <div className="flex items-center gap-2 text-base font-bold text-white">
            <UserIcon className="w-5 h-5 text-cinema-red" /> Personal Details
          </div>
          <div>
            <label className="text-xs text-slate-400 block mb-1">Email (read-only)</label>
            <input
              type="email"
              value={user?.email || ''}
              disabled
              className="w-full bg-cinema-elevated/50 border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-slate-400"
            />
          </div>
          <div>
            <label className="text-xs text-slate-300 block mb-1">Full Name</label>
            <input
              type="text"
              required
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <div>
            <label className="text-xs text-slate-300 block mb-1">Mobile Number</label>
            <input
              type="tel"
              required
              value={mobileNumber}
              onChange={(e) => setMobileNumber(e.target.value)}
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <button
            type="submit"
            disabled={savingProfile}
            className="w-full py-2.5 rounded-xl bg-cinema-red hover:bg-cinema-red-hover text-sm font-bold text-white transition"
          >
            {savingProfile ? 'Saving...' : 'Save Changes'}
          </button>
        </form>

        <form
          onSubmit={handleChangePassword}
          className="rounded-2xl bg-cinema-surface border border-cinema-border p-6 space-y-4"
        >
          <div className="flex items-center gap-2 text-base font-bold text-white">
            <KeyRound className="w-5 h-5 text-cinema-red" /> Change Password
          </div>
          <div>
            <label className="text-xs text-slate-300 block mb-1">Current Password</label>
            <input
              type="password"
              required
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <div>
            <label className="text-xs text-slate-300 block mb-1">New Password</label>
            <input
              type="password"
              required
              minLength={6}
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <div>
            <label className="text-xs text-slate-300 block mb-1">Confirm New Password</label>
            <input
              type="password"
              required
              minLength={6}
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-3.5 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
          </div>
          <button
            type="submit"
            disabled={changingPwd}
            className="w-full py-2.5 rounded-xl bg-cinema-elevated hover:bg-slate-700 border border-cinema-border text-sm font-bold text-white transition"
          >
            {changingPwd ? 'Updating...' : 'Update Password'}
          </button>
        </form>
      </div>
    </div>
  );
};
