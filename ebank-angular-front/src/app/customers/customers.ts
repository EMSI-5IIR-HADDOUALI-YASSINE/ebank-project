import { Component, inject, signal } from '@angular/core';
import { Api, Customer } from '../services/api';

@Component({
  selector: 'app-customers',
  templateUrl: './customers.html'
})
export class Customers {
  private readonly api = inject(Api);
  protected readonly customers = signal<Customer[]>([]);

  constructor() {
    this.api.customers().subscribe(data => this.customers.set(data));
  }
}
