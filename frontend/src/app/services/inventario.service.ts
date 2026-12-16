
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface Inventario {
  idInventario: number;
  producto: {
    idProducto: number;
    nombre: string;
  };
  stockActual: number;
  stockMinimo: number;
  ubicacion: string | null;
  fechaActualizacion: string | null;
}

export interface MovimientoInventario {
  idMovimiento: number;
  inventario: Inventario;
  tipoMovimiento: 'ENTRADA' | 'SALIDA' | 'AJUSTE';
  cantidad: number;
  motivo: string | null;
  fechaMovimiento: string | null;
}

export interface InventarioRequest {
  producto: {
    idProducto: number;
  };
  stockActual: number;
  stockMinimo: number;
  ubicacion: string | null;
}

export interface MovimientoRequest {
  inventario: {
    idInventario: number;
  };
  tipoMovimiento: 'ENTRADA' | 'SALIDA' | 'AJUSTE';
  cantidad: number;
  motivo: string;
}

@Injectable({
  providedIn: 'root'
})
export class InventarioService {

  private http = inject(HttpClient);
  private auth = inject(AuthService);

  private readonly apiUrl = 'http://localhost:8080/api';

  private obtenerHeaders(): HttpHeaders {
    const token = this.auth.obtenerToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token ?? ''}`
    });
  }

  listarInventario(): Observable<Inventario[]> {
    return this.http.get<Inventario[]>(
      `${this.apiUrl}/inventario`,
      { headers: this.obtenerHeaders() }
    );
  }

  buscarInventario(id: number): Observable<Inventario> {
    return this.http.get<Inventario>(
      `${this.apiUrl}/inventario/${id}`,
      { headers: this.obtenerHeaders() }
    );
  }

  guardarInventario(
    datos: InventarioRequest
  ): Observable<Inventario> {
    return this.http.post<Inventario>(
      `${this.apiUrl}/inventario`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  actualizarInventario(
    id: number,
    datos: Partial<InventarioRequest>
  ): Observable<Inventario> {
    return this.http.put<Inventario>(
      `${this.apiUrl}/inventario/${id}`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }

  listarMovimientos(): Observable<MovimientoInventario[]> {
    return this.http.get<MovimientoInventario[]>(
      `${this.apiUrl}/movimientos-inventario`,
      { headers: this.obtenerHeaders() }
    );
  }

  listarMovimientosPorInventario(
    id: number
  ): Observable<MovimientoInventario[]> {
    return this.http.get<MovimientoInventario[]>(
      `${this.apiUrl}/movimientos-inventario/inventario/${id}`,
      { headers: this.obtenerHeaders() }
    );
  }

  registrarMovimiento(
    datos: MovimientoRequest
  ): Observable<MovimientoInventario> {
    return this.http.post<MovimientoInventario>(
      `${this.apiUrl}/movimientos-inventario`,
      datos,
      { headers: this.obtenerHeaders() }
    );
  }
}
