import { useMemo } from 'react'
import { MapContainer, TileLayer, CircleMarker, Popup } from 'react-leaflet'

function formatTime(epoch) {
  return epoch ? new Date(epoch).toLocaleString() : 'Unknown time'
}

function getMarkerColor(magnitude) {
  if (magnitude >= 6) return '#d9534f'
  if (magnitude >= 4) return '#f0ad4e'
  return '#5cb85c'
}

function getMarkerRadius(magnitude) {
  if (!magnitude || magnitude <= 0) return 5
  return Math.min(18, Math.max(6, magnitude * 2.5))
}

function getMapCenter(earthquakes) {
  if (!earthquakes.length) {
    return [0, 0]
  }

  const valid = earthquakes.filter((quake) => quake.latitude != null && quake.longitude != null)
  if (!valid.length) {
    return [0, 0]
  }

  const total = valid.reduce(
    (acc, quake) => {
      acc.lat += quake.latitude
      acc.lng += quake.longitude
      return acc
    },
    { lat: 0, lng: 0 },
  )

  return [total.lat / valid.length, total.lng / valid.length]
}

export default function EarthquakeMap({ earthquakes }) {
  const validQuakes = useMemo(
    () => earthquakes.filter((quake) => quake.latitude != null && quake.longitude != null),
    [earthquakes],
  )

  const center = useMemo(() => getMapCenter(validQuakes), [validQuakes])

  return (
    <div style={{ height: '420px', width: '100%' }}>
      <MapContainer center={center} zoom={Math.max(2, validQuakes.length ? 2 : 1)} scrollWheelZoom={false} style={{ height: '100%', width: '100%' }}>
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        {validQuakes.map((quake) => (
          <CircleMarker
            key={quake.externalId || `${quake.latitude}-${quake.longitude}`}
            center={[quake.latitude, quake.longitude]}
            pathOptions={{
              color: getMarkerColor(quake.magnitude),
              fillColor: getMarkerColor(quake.magnitude),
              fillOpacity: 0.75,
            }}
            radius={getMarkerRadius(quake.magnitude)}
          >
            <Popup>
              <div>
                <strong>Magnitude:</strong> {quake.magnitude?.toFixed(1) ?? 'N/A'}
              </div>
              <div>
                <strong>Place:</strong> {quake.place || 'Unknown'}
              </div>
              <div>
                <strong>Time:</strong> {formatTime(quake.time)}
              </div>
            </Popup>
          </CircleMarker>
        ))}
      </MapContainer>

      {!validQuakes.length && (
        <div className="text-center text-muted mt-2">
          No valid earthquake coordinates available to render the map.
        </div>
      )}
    </div>
  )
}
