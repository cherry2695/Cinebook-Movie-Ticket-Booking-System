import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Clapperboard, UserPlus } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { extractApiErrorMessage } from '../../api/axiosClient';
import toast from 'react-hot-toast';

const registerSchema = z
  .object({
    fullName: z.string().min(2, 'Full name must be at least 2 characters'),
    email: z.string().email('Enter a valid email address'),
    mobileNumber: z.string().regex(/^[0-9+\-\s]{10,15}$/, 'Enter a valid 10–15 digit mobile number'),
    password: z.string().min(6, 'Password must be at least 6 characters'),
    confirmPassword: z.string().min(6, 'Confirm your password'),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  });

type RegisterForm = z.infer<typeof registerSchema>;

export const RegisterPage: React.FC = () => {
  const { register: registerUser } = useAuth();
  const navigate = useNavigate();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
  });

  const onSubmit = async (data: RegisterForm) => {
    try {
      const res = await registerUser(data);
      toast.success(`Welcome to CineBook, ${res.user.fullName}!`);
      navigate('/');
    } catch (err) {
      toast.error(extractApiErrorMessage(err, 'Registration failed'));
    }
  };

  return (
    <div className="min-h-[85vh] flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md rounded-3xl bg-cinema-surface border border-cinema-border p-8 shadow-2xl space-y-6">
        <div className="text-center space-y-2">
          <div className="w-12 h-12 rounded-2xl bg-cinema-red mx-auto flex items-center justify-center shadow-lg shadow-cinema-red/30">
            <Clapperboard className="w-6 h-6 text-white" />
          </div>
          <h1 className="text-2xl font-extrabold text-white">Create Your Account</h1>
          <p className="text-sm text-slate-400">Join CineBook for instant movie tickets &amp; rewards</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Full Name</label>
            <input
              type="text"
              {...register('fullName')}
              placeholder="Aarav Sharma"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.fullName && <p className="text-xs text-rose-400 mt-1">{errors.fullName.message}</p>}
          </div>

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
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Mobile Number</label>
            <input
              type="tel"
              {...register('mobileNumber')}
              placeholder="9876543210"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.mobileNumber && (
              <p className="text-xs text-rose-400 mt-1">{errors.mobileNumber.message}</p>
            )}
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Password</label>
            <input
              type="password"
              {...register('password')}
              placeholder="At least 6 characters"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.password && <p className="text-xs text-rose-400 mt-1">{errors.password.message}</p>}
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">Confirm Password</label>
            <input
              type="password"
              {...register('confirmPassword')}
              placeholder="Re-enter password"
              className="w-full bg-cinema-elevated border border-cinema-border rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-cinema-red"
            />
            {errors.confirmPassword && (
              <p className="text-xs text-rose-400 mt-1">{errors.confirmPassword.message}</p>
            )}
          </div>

          <button
            type="submit"
            disabled={isSubmitting}
            className="w-full py-3 rounded-xl bg-cinema-red hover:bg-cinema-red-hover font-bold text-sm text-white flex items-center justify-center gap-2 transition disabled:opacity-50"
          >
            <UserPlus className="w-4 h-4" />
            {isSubmitting ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <p className="text-center text-sm text-slate-400">
          Already have an account?{' '}
          <Link to="/login" className="text-cinema-red font-semibold hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
};
