const SEAT_LABEL = {
  AVAILABLE: 'Available',
  HELD: 'Reserved',
  BOOKED: 'Sold',
}

export default function SeatGrid({ rows, selected, onToggle }) {
  return (
    <div className="card">
      <div className="screen">SCREEN</div>
      {rows.map((row) => (
        <div className="seat-row" key={row.label}>
          <div className="row-label">{row.label}</div>
          {row.seats.map((seat) => {
            const isSelected = selected.includes(seat.id)
            const className = `seat ${seat.status}${isSelected ? ' selected' : ''}`
            const statusLabel = SEAT_LABEL[seat.status] || seat.status
            return (
              <button
                key={seat.id}
                type="button"
                className={className}
                onClick={() => onToggle(seat)}
                disabled={seat.status !== 'AVAILABLE'}
                title={`${seat.label} · ${statusLabel}`}
              >
                {seat.number}
              </button>
            )
          })}
        </div>
      ))}
      <div className="legend">
        <span><i className="swatch available" /> Available</span>
        <span><i className="swatch mine" /> Selected</span>
        <span><i className="swatch held" /> Reserved</span>
        <span><i className="swatch booked" /> Sold</span>
      </div>
    </div>
  )
}
