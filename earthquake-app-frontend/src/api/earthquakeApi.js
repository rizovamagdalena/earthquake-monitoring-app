import axios from 'axios'

const client = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

export async function fetchEarthquakes(minMag = 2, after) {
  const params = { minMag }

  if (after) {
    params.after = new Date(after).getTime()
  }

  const response = await client.post('/earthquakes/fetch', null, { params })
  return response.data
}

export async function getAllEarthquakes() {
  const response = await client.get('/earthquakes')
  return response.data
}

export async function deleteEarthquake(externalId) {
  const response = await client.delete(`/earthquakes/${externalId}`)
  return response.data
}
