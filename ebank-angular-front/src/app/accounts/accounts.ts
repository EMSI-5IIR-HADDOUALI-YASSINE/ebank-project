import { Component, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Account, Api } from '../services/api';

@Component({
  selector: 'app-accounts',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './accounts.html'
})
export class Accounts {
  private readonly api = inject(Api);
  protected readonly accounts = signal<Account[]>([]);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(): void {
    this.api.accounts().subscribe({
      next: data => { this.accounts.set(data); this.error.set(null); },
      error: e => this.error.set('Impossible de charger les comptes : ' + (e.message ?? e))
    });
  }
}
