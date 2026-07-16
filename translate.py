import os

replacements = {
    "fragment_analytics.xml": [
        ('"Ride Analytics"', '"Estadísticas"'),
        ('"Total KM"', '"KM Totales"'),
        ('"Rides"', '"Viajes"'),
        ('"Avg km/h"', '"Promedio km/h"'),
        ('"Recent Trips"', '"Viajes Recientes"')
    ],
    "fragment_connection.xml": [
        ('"Ride Connect"', '"Conexión"'),
        ('"Vehicle Status"', '"Estado del Vehículo"'),
        ('"Not Connected"', '"No Conectado"'),
        ('"Disconnected"', '"Desconectado"'),
        ('"SCAN AND CONNECT"', '"ESCANEAR Y CONECTAR"'),
        ('"DISCONNECT"', '"DESCONECTAR"'),
        ('"Nearby Vehicles"', '"Vehículos Cercanos"')
    ],
    "fragment_music.xml": [
        ('"Music"', '"Música"'),
        ('"No Media Playing"', '"No hay multimedia"'),
        ('"Connect a media player"', '"Conecta un reproductor"')
    ],
    "fragment_settings.xml": [
        ('"Settings"', '"Ajustes"'),
        ('"Ride Analytics"', '"Estadísticas de Viaje"'),
        ('"Track distance, speed and history"', '"Mide distancia, velocidad e historial"'),
        ('"Phone Battery Guard"', '"Alarma de Batería"'),
        ('"Alert on bike cluster when phone is low"', '"Alerta en la moto si la batería está baja"'),
        ('"Auto Do Not Disturb"', '"No Molestar Automático"'),
        ('"Silence phone automatically while riding"', '"Silencia el celular al conducir"'),
        ('"Music Info Sync"', '"Sincronización de Música"'),
        ('"Show song title and artist on bike"', '"Muestra canción y artista en la moto"'),
        ('"Grant Access"', '"Dar Permiso"'),
        ('"Grant DND Permission"', '"Dar Permiso (No Molestar)"')
    ]
}

base_path = "app/src/main/res/layout"

for filename, rules in replacements.items():
    filepath = os.path.join(base_path, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    for old, new in rules:
        content = content.replace(old, new)
        
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)

print("Translation applied successfully.")
