
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('ARTENIA - Aplicación principal', () => {

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
    }).compileComponents();
  });

  it('debe crear correctamente la aplicación ARTENIA', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;

    expect(app).toBeTruthy();
  });

});
