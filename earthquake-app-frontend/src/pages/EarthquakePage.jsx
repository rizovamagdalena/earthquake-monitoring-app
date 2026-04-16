import { useEffect, useState } from 'react'
import { deleteEarthquake, fetchEarthquakes, getAllEarthquakes } from '../api/earthquakeApi'
import EarthquakeMap from '../components/EarthquakeMap'
import EarthquakeTable from '../components/EarthquakeTable'

export default function EarthquakePage() {
  const [earthquakes, setEarthquakes] = useState([])
  const [loading, setLoading] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState('')
  const [minMag, setMinMag] = useState(2)
  const [after, setAfter] = useState('')

  useEffect(() => {
    loadEarthquakes()
  }, [])

  async function loadEarthquakes() {
    setLoading(true)
    setError('')

    try {
      const data = await getAllEarthquakes()
      setEarthquakes(data)
    } catch (err) {
      setError('Unable to load earthquake records. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  async function handleFetchRecent() {
  setLoading(true)
  setError('')

  try {
    const minMagnitude = Number(minMag) || 2

    let afterParam = undefined

    if (after) {
      const [hours, minutes] = after.split(':').map(Number)

      const now = new Date()
      now.setHours(hours, minutes, 0, 0)

      afterParam = now.getTime()
    }

    await fetchEarthquakes(minMagnitude, afterParam)
    await loadEarthquakes()

  } catch (err) {
    setError('Unable to fetch recent earthquakes. Please try again.')
  } finally {
    setLoading(false)
  }
}

  async function handleDelete(externalId) {
    setDeleting(true)
    setError('')

    try {
      await deleteEarthquake(externalId)
      setEarthquakes((current) => current.filter((item) => item.externalId !== externalId))
    } catch (err) {
      setError('Unable to delete earthquake record. Please try again.')
    } finally {
      setDeleting(false)
    }
  }

  return (
    <main className="container py-4">
      <div class="d-flex justify-content-center mb-4">
        <div class="text-center">
          <h1 class="h3 mb-2">Earthquake Monitoring Dashboard</h1>
          <p class="text-muted mb-0">Live connected view of earthquake records.</p>
        </div>
      </div>

      <section className="card mb-4 shadow-sm">
        <div className="card-body">
          <h2 className="h5 card-title">Fetch recent earthquakes</h2>
          <div className="row g-3 align-items-end">
            <div className="col-sm-6 col-lg-3">
              <label htmlFor="minMag" className="form-label">
                Minimum magnitude
              </label>
              <input
                id="minMag"
                type="number"
                step="0.1"
                min="0"
                className="form-control"
                value={minMag}
                onChange={(event) => setMinMag(event.target.value === '' ? 2 : Number(event.target.value))}
              />
            </div>
            <div className="col-sm-6 col-lg-4">
              <label htmlFor="after" className="form-label">
                After time (optional)
              </label>
              <input
                id="after"
                type="time"
                className="form-control"
                value={after}
                onChange={(event) => setAfter(event.target.value)}
              />
            </div>
            <div className="col-sm-12 col-lg-5 d-flex gap-2">
              <button type="button" className="btn btn-primary" onClick={handleFetchRecent} disabled={loading} justify-content-center>
                Fetch Recent Earthquakes
              </button>
          
            </div>
          </div>
          <p className="small text-muted mt-3 mb-0">
            You can fetch recent earthquakes from the USGS feed by specifying a minimum magnitude(if you dont the default is 2) and an optional time filter to only get earthquakes that occurred after a certain time today.
          </p>
        </div>
      </section>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      {!loading && (
        <section className="card mb-4 shadow-sm">
          <div className="card-body">
            <h2 className="h5 card-title">Earthquake Map</h2>
            <EarthquakeMap earthquakes={earthquakes} />
          </div>
        </section>
      )}

      {loading ? (
        <div className="text-center py-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <p className="mt-3 mb-0">Loading earthquake data...</p>
        </div>
      ) : (
        <EarthquakeTable earthquakes={earthquakes} onDelete={handleDelete} deleting={deleting} />
      )}
    </main>
  )
}
