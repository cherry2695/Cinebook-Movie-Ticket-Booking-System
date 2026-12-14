import React, { useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { adminApi } from '../../api/adminApi';
import { extractApiErrorMessage } from '../../api/axiosClient';
import { User } from '../../types';
import { AdminSidebar } from '../../components/admin/AdminSidebar';
import toast from 'react-hot-toast';

export const AdminUsersPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [search, setSearch] = useState('');

  const loadUsers = () => {
    adminApi.getUsers({ search, size: 50 }).then((res) => setUsers(res.content));
  };

  useEffect(() => {
    loadUsers();
  }, [search]);

  const handleToggle = async (id: number) => {
    try {
      await adminApi.toggleUserActive(id);
      toast.success('User status updated');
      loadUsers();
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Could not update user'));
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col lg:flex-row gap-8">
      <AdminSidebar />
      <div className="flex-1 space-y-6">
        <div>
          <h1 className="text-2xl font-extrabold text-white">User Management</h1>
          <p className="text-xs text-slate-400">View registered accounts and toggle active access</p>
        </div>

        <div className="relative max-w-md">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search by name, email, or phone..."
            className="w-full bg-cinema-surface border border-cinema-border rounded-xl pl-10 pr-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
          />
        </div>

        <div className="rounded-2xl bg-cinema-surface border border-cinema-border overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="text-slate-400 border-b border-cinema-border">
                <th className="p-4">Name</th>
                <th className="p-4">Email</th>
                <th className="p-4">Mobile</th>
                <th className="p-4">Role</th>
                <th className="p-4">Status</th>
                <th className="p-4 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-cinema-border/60">
              {users.map((u) => (
                <tr key={u.id} className="text-slate-200">
                  <td className="p-4 font-bold text-white">{u.fullName}</td>
                  <td className="p-4">{u.email}</td>
                  <td className="p-4">{u.mobileNumber}</td>
                  <td className="p-4">
                    <span
                      className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        u.role === 'ADMIN'
                          ? 'bg-amber-500/20 text-amber-300'
                          : 'bg-slate-700 text-slate-200'
                      }`}
                    >
                      {u.role}
                    </span>
                  </td>
                  <td className="p-4">
                    <span className={u.active ? 'text-emerald-400 font-semibold' : 'text-rose-400'}>
                      {u.active ? 'ACTIVE' : 'DISABLED'}
                    </span>
                  </td>
                  <td className="p-4 text-right">
                    {u.role !== 'ADMIN' && (
                      <button
                        onClick={() => handleToggle(u.id)}
                        className="px-3 py-1 rounded-lg bg-cinema-elevated border border-cinema-border hover:border-slate-500 text-xs font-semibold"
                      >
                        {u.active ? 'Deactivate' : 'Activate'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
