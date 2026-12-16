import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MensajeRecuperacion {
  mensaje: string;
}

@Injectable({
  providedIn: 'root'
})
export class RecuperacionContrasenaService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/usuarios';

  solicitarRecuperacion(
    correo: string
  ): Observable<MensajeRecuperacion> {

    return this.http.post<MensajeRecuperacion>(
      `${this.apiUrl}/recuperar-contrasena`,
      { correo }
    );
  }

  restablecerContrasena(
    token: string,
    nuevaPassword: string
  ): Observable<MensajeRecuperacion> {

    return this.http.post<MensajeRecuperacion>(
      `${this.apiUrl}/restablecer-contrasena`,
      { token, nuevaPassword }
    );
  }
}
