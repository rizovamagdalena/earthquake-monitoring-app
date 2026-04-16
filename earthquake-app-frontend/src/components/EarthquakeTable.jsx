import React from 'react'

function formatTime(epoch) {
  return new Date(epoch).toLocaleString()
}

export default function EarthquakeTable({ earthquakes, onDelete, deleting }) {
    // console.log("RENDER earthquakes:", earthquakes)
    // console.log("IS ARRAY:", Array.isArray(earthquakes))

    if (!earthquakes.length) {
        return (
            <div className="alert alert-secondary text-center" role="alert">
                No earthquake records available.
            </div>
        )
    }                       

    return (                 
        <div className="table-responsive">
            <table className="table table-hover align-middle">
                <thead className="table-light">
                    <tr>
                        <th scope="col">Magnitude</th>
                        <th scope="col">Mag Type</th>
                        <th scope="col">Place</th>
                        <th scope="col">Title</th>
                        <th scope="col">Time</th>
                        <th scope="col">Latitude</th>
                        <th scope="col">Longitude</th>
                        <th scope="col">External ID</th>
                        {onDelete && <th scope="col">Actions</th>}
                    </tr>
                </thead>
                <tbody>
                    {earthquakes.map((quake) => {
                        // console.log("FULL QUAKE OBJECT:", JSON.stringify(quake))
                        return (
                            <tr key={quake.externalId}>
                                <td>{quake.magnitude?.toFixed(1)}</td>
                                <td>{quake.magType || '-'}</td>
                                <td>{quake.place || '-'}</td>
                                <td>{quake.title || '-'}</td>
                                <td>{quake.time ? formatTime(quake.time) : '-'}</td>
                                <td>{quake.latitude ?? '-'}</td>
                                <td>{quake.longitude ?? '-'}</td>
                                <td>{quake.externalId || '-'}</td>
                                {onDelete && (
                                    <td>
                                        <button
                                            type="button"
                                            className="btn btn-sm btn-outline-danger"
                                            disabled={deleting}
                                            onClick={() => {
                                                // console.log("DELETE CLICK:", quake.externalId)
                                                onDelete(quake.externalId)
                                            }}
                                        >
                                            Delete
                                        </button>
                                    </td>
                                )}
                            </tr>
                        )
                    })}
                </tbody>
            </table>
        </div>
    )
}                     