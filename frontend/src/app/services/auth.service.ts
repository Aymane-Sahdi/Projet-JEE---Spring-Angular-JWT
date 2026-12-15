import { Inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

const TOKEN_KEY = 'jwt-token';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  isAuthenticated = false;
  username?: string;
  roles: string[] = [];
  accessToken?: string;

  constructor(private http: HttpClient,
              private router: Router,
              @Inject(PLATFORM_ID) private platformId: object) {
    this.loadTokenFromStorage();
  }

  public login(username: string, password: string): Observable<{ accessToken: string }> {
    return this.http
      .post<{ accessToken: string }>(environment.backendHost + '/auth/login', { username, password })
      .pipe(tap(data => this.loadProfile(data.accessToken)));
  }

  public logout(): void {
    this.isAuthenticated = false;
    this.username = undefined;
    this.roles = [];
    this.accessToken = undefined;
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(TOKEN_KEY);
    }
    this.router.navigateByUrl('/login');
  }

  public isAdmin(): boolean {
    return this.roles.includes('ADMIN');
  }

  private loadProfile(token: string): void {
    const payload = this.decode(token);
    if (!payload || payload.exp * 1000 < Date.now()) {
      this.logout();
      return;
    }
    this.accessToken = token;
    this.isAuthenticated = true;
    this.username = payload.sub;
    this.roles = (payload.scope ?? '').split(' ').filter((r: string) => r);
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(TOKEN_KEY, token);
    }
  }

  private loadTokenFromStorage(): void {
    if (!isPlatformBrowser(this.platformId)) return;
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
      const payload = this.decode(token);
      if (payload && payload.exp * 1000 > Date.now()) {
        this.loadProfile(token);
      } else {
        localStorage.removeItem(TOKEN_KEY);
      }
    }
  }

  /** Reads the JWT payload (base64url) without checking the signature; the server does that. */
  private decode(token: string): any {
    try {
      const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(part.padEnd(part.length + (4 - part.length % 4) % 4, '=')));
    } catch {
      return null;
    }
  }
}
