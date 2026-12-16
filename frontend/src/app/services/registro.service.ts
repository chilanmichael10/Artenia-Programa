
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface RegistroRequest {
  idRol: number;
  nombres: string;
  apellidos: string;
  correo: string;
  password: string;
  telefono: string | null;
}

export interface RegistroResponse {
  idUsuario: number;
  idRol: number;
  nombres: string;
  apellidos: string;
  correo: string;
  telefono: string | null;
  estado: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class RegistroService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/usuarios';

  registrar(datos: RegistroRequest): Observable<RegistroResponse> {

    return this.http.post<RegistroResponse>(
      `${this.apiUrl}/registro`,
      datos
    );
  }
}
