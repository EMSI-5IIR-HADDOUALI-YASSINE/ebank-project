import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../services/api';

interface Message { from: 'user' | 'bot'; text: string; }

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html'
})
export class Chat {
  private readonly api = inject(Api);
  // Une conversation (mémoire de l'agent) par session de navigateur
  private readonly conversationId = 'web-' + Math.random().toString(36).slice(2, 10);

  protected query = '';
  protected readonly messages = signal<Message[]>([]);
  protected readonly loading = signal(false);

  protected send(): void {
    const q = this.query.trim();
    if (!q || this.loading()) return;
    this.messages.update(m => [...m, { from: 'user', text: q }]);
    this.query = '';
    this.loading.set(true);
    this.api.chat(q, this.conversationId).subscribe({
      next: answer => {
        this.messages.update(m => [...m, { from: 'bot', text: answer }]);
        this.loading.set(false);
      },
      error: e => {
        this.messages.update(m => [...m, { from: 'bot', text: 'Erreur : ' + (e.message ?? e) }]);
        this.loading.set(false);
      }
    });
  }
}
