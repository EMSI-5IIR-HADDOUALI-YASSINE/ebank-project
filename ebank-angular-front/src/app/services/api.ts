import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Tout passe par la Gateway (Spring Cloud Gateway)
export const GATEWAY = 'http://localhost:8888';

export interface Customer { id: number; name: string; email: string; }
export interface Account {
  id: string;
  balance: number;
  createdAt: string;
  type: 'CURRENT_ACCOUNT' | 'SAVING_ACCOUNT';
  customer: Customer;
}

@Injectable({ providedIn: 'root' })
export class Api {
  private readonly http = inject(HttpClient);

  accounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${GATEWAY}/accounts`);
  }

  customers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${GATEWAY}/customers`);
  }

  chat(query: string, conversationId: string): Observable<string> {
    return this.http.get(`${GATEWAY}/chat`, {
      params: { query, conversationId },
      responseType: 'text'
    });
  }
}
