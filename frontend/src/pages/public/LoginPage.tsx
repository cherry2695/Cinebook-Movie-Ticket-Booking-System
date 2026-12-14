import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Clapperboard, LogIn } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { extractApiErrorMessage } from '../../api/axiosClient';
import toast from 'react-hot-toast';

const loginSchema = z.object({
  email: z.string().email('Enter a valid email address'),
  password: z.string().min(1, 'Password is required'),
});

type LoginForm = z.infer<typeof loginSchema>;

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = (location.state as { from?: string } | null)?.from || '/';

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (data: LoginForm) => {
    try {
      const res = await login(data.email, data.password);
      toast.success(`Welcome back, ${res.user.fullName}!`);
      if (res.user.role === 'ADMIN' && redirectTo === '/') {
        navigate('/admin');
      } else {
        navigate(redirectTo);
      }
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Invalid email or password'));
    }
  };

  return (
    <div className="min-h-[80vh] flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md rounded-3xl bg-cinema-surface border border-cinema-border p-8 shadow-2xl space-y-6">
        <div className="text-center space-y-2">
          <div className="w-12 h-12 rounded-2xl bg-cinema-red mx-auto flex items-center justify-center shadow-lg shadow-cinema-red/30">
            <Clapperboard className="w-6 h-6 text-white" />
          </div>
          <h1 className="text-2xl font-extrabold text-white">Sign in to CineBook</h1>
          <p className="text-sm text-slate-400">Book seats, order snacks, and access your e-tickets</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Email Address</label>
            <input
              type="email"
              {...register('email')}
              placeholder="you@example.com"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.email && <p className="text-xs text-rose-400 mt-1">{errors.email.message}</p>}
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Password</label>
            <input
              type="password"
              {...register('password')}
              placeholder="••••••••"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.password && <p className="text-xs text-rose-400 mt-1">{errors.password.message}</p>}
          </div>

          <button
            type="submit"
            disabled={isSubmitting}
            className="w-full py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover font-bold text-sm text-white flex items-center justify-center gap-2 transition disabled:opacity-50"
          >
            <LogIn className="w-4 h-4" />
            {isSubmitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="rounded-xl bg-cinema-elevated/70 border border-cinema-border p-3.5 text-xs text-slate-400 space-y-2">
          <div className="flex items-center justify-between">
            <span className="font-semibold text-slate-200">Demo Customer:</span>
            <button
              type="button"
              onClick={() => {
                setValue('email', 'aarav@cinebook.com');
                setValue('password', 'Customer@123');
              }}
              className="text-cinema-red font-bold hover:underline"
            >
              Auto-fill
            </button>
          </div>
          <p>aarav@cinebook.com / Customer@123</p>
        </div>

        <p className="text-center text-sm text-slate-400">
          New to CineBook?{' '}
          <Link to="/register" className="text-cinema-red font-semibold hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
};
