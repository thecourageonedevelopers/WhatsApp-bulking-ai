import { create } from 'zustand';
import { persist } from 'zustand/middleware';

export const useAuthStore = create()(
  persist(
    (set) => ({
      token: null,
      refreshToken: null,
      userId: null,
      tenantId: null,
      email: null,
      fullName: null,
      role: null,
      isAuthenticated: false,

      login: (response) => {
        localStorage.setItem('access_token', response.accessToken);
        localStorage.setItem('refresh_token', response.refreshToken);
        set({
          token: response.accessToken,
          refreshToken: response.refreshToken,
          userId: response.userId,
          tenantId: response.tenantId,
          email: response.email,
          fullName: response.fullName,
          role: response.role,
          isAuthenticated: true,
        });
      },

      logout: () => {
        localStorage.removeItem('access_token');
        localStorage.removeItem('refresh_token');
        set({
          token: null,
          refreshToken: null,
          userId: null,
          tenantId: null,
          email: null,
          fullName: null,
          role: null,
          isAuthenticated: false,
        });
      },
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({
        isAuthenticated: state.isAuthenticated,
        email: state.email,
        fullName: state.fullName,
        role: state.role,
      }),
    }
  )
);
