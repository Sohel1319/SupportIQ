
import { useEffect, useState } from 'react'
import './App.css'

function App() {
  const [tickets, setTickets] = useState([])
  const [search, setSearch] = useState('')
  const [activeFilter, setActiveFilter] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // Server-side pagination state
  const [page, setPage] = useState(0)
  const [pageSize, setPageSize] = useState(5)
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [refreshKey, setRefreshKey] = useState(0)
  // Create ticket form state
  const [showCreateForm, setShowCreateForm] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [createError, setCreateError] = useState('')

    // Edit ticket form state
    const [editingTicket, setEditingTicket] = useState(null)
    const [editSubmitting, setEditSubmitting] = useState(false)
    const [editError, setEditError] = useState('')

  // Update ticket status state
  const [updatingTicketId, setUpdatingTicketId] = useState(null)
  const [statusUpdateError, setStatusUpdateError] = useState('')

  // Delete ticket state
  const [deletingTicketId, setDeletingTicketId] = useState(null)
  const [deleteError, setDeleteError] = useState('')

  // Ticket details modal state
  const [selectedTicket, setSelectedTicket] = useState(null)

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    priority: 'MEDIUM',
    category: 'GENERAL',
  })

  // Fetch tickets using server-side pagination, search and filters
  useEffect(() => {
    const fetchTickets = async () => {
      try {
        setLoading(true)
        setError('')

        const params = new URLSearchParams({
          page: String(page),
          size: String(pageSize),
          sortBy: 'id',
          direction: 'desc',
        })

        if (search.trim()) {
          params.append('title', search.trim())
        }

        if (activeFilter !== 'ALL') {
          params.append('status', activeFilter)
        }

        const response = await fetch(
          `/api/tickets/filter/page?${params.toString()}`
        )

        if (!response.ok) {
          throw new Error(
            `Failed to load tickets. Status: ${response.status}`
          )
        }

        const data = await response.json()

        setTickets(data.content)
        setTotalElements(data.totalElements)
        setTotalPages(data.totalPages)
      } catch (err) {
        setError(err.message || 'Something went wrong.')
      } finally {
        setLoading(false)
      }
    }

    fetchTickets()
  }, [page, pageSize, search, activeFilter, refreshKey])


// Handle form input changes
  const handleFormChange = (event) => {
    const { name, value } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  // Open Ticket Details modal
  const handleViewDetails = (ticket) => {
    setSelectedTicket(ticket)
  }

  // Open Edit Ticket form with existing ticket details
  const handleEditClick = (ticket) => {
    setEditError('')

    setEditingTicket({
      id: ticket.id,
      title: ticket.title,
      description: ticket.description || '',
      priority: ticket.priority,
      category: ticket.category,
    })
  }

  // Update an existing ticket through the backend
  const handleUpdateTicket = async (event) => {
    event.preventDefault()
    setEditError('')

    if (!editingTicket.title.trim() || !editingTicket.description.trim()) {
      setEditError('Title and description are required.')
      return
    }

    try {
      setEditSubmitting(true)

      const response = await fetch(`/api/tickets/${editingTicket.id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          title: editingTicket.title.trim(),
          description: editingTicket.description.trim(),
          priority: editingTicket.priority,
          category: editingTicket.category,
        }),
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Failed to update ticket.')
      }



      // Refresh the current page from the backend
      setRefreshKey((previous) => previous + 1)

      setEditingTicket(null)
    } catch (err) {
      setEditError(err.message || 'Unable to update ticket.')
    } finally {
      setEditSubmitting(false)
    }
  }
  // Create a new ticket through the backend
  const handleCreateTicket = async (event) => {
    event.preventDefault()
    setCreateError('')

    if (!formData.title.trim() || !formData.description.trim()) {
      setCreateError('Title and description are required.')
      return
    }

    try {
      setSubmitting(true)

      const response = await fetch('/api/tickets', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          title: formData.title.trim(),
          description: formData.description.trim(),
          priority: formData.priority,
          category: formData.category,
        }),
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Failed to create ticket.')
      }



      // Return to the first page and refresh the dashboard
      setPage(0)
      setRefreshKey((previous) => previous + 1)

      // Reset the form
      setFormData({
        title: '',
        description: '',
        priority: 'MEDIUM',
        category: 'GENERAL',
      })

      setShowCreateForm(false)
    } catch (err) {
      setCreateError(err.message || 'Unable to create ticket.')
    } finally {
      setSubmitting(false)
    }
  }

    // Update ticket status through the backend
    const handleStatusChange = async (ticketId, newStatus) => {
      setStatusUpdateError('')

      try {
        setUpdatingTicketId(ticketId)

        const response = await fetch(`/api/tickets/${ticketId}/status`, {
          method: 'PATCH',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            status: newStatus,
          }),
        })

        if (!response.ok) {
          const message = await response.text()
          throw new Error(message || 'Failed to update ticket status.')
        }

        // Refresh the current page from the backend
        setRefreshKey((previous) => previous + 1)
      } catch (err) {
        setStatusUpdateError(
          err.message || 'Unable to update ticket status.'
        )
      } finally {
        setUpdatingTicketId(null)
      }
    }

    // Delete a ticket through the backend
    const handleDeleteTicket = async (ticketId) => {
      const confirmed = window.confirm(
        `Are you sure you want to delete ticket TKT-${String(ticketId).padStart(4, '0')}? This action cannot be undone.`
      )

      if (!confirmed) {
        return
      }

      setDeleteError('')

      try {
        setDeletingTicketId(ticketId)

        const response = await fetch(`/api/tickets/${ticketId}`, {
          method: 'DELETE',
        })

        if (!response.ok) {
          const message = await response.text()
          throw new Error(message || 'Failed to delete ticket.')
        }

        // Refresh the current page from the backend
        setRefreshKey((previous) => previous + 1)
      } catch (err) {
        setDeleteError(err.message || 'Unable to delete ticket.')
      } finally {
        setDeletingTicketId(null)
      }
    }


// Dashboard statistics
  const openCount = tickets.filter((t) => t.status === 'OPEN').length

  const progressCount = tickets.filter(
    (t) => t.status === 'IN_PROGRESS'
  ).length

  const resolvedCount = tickets.filter(
    (t) => t.status === 'RESOLVED'
  ).length

  const today = new Date().toLocaleDateString('en-IN', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  })

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">S</div>
          <span>
            Support<span className="brand-light">IQ</span>
          </span>
        </div>

        <div className="sidebar-section">
          <p className="sidebar-label">WORKSPACE</p>

          <button className="nav-item active">
            <span className="nav-icon">▦</span>
            Dashboard
          </button>

          <button className="nav-item">
            <span className="nav-icon">▤</span>
            All Tickets
            <span className="nav-count">{totalElements}</span>
          </button>

          <button className="nav-item">
            <span className="nav-icon">◷</span>
            My Tasks
          </button>
        </div>

        <div className="sidebar-section">
          <p className="sidebar-label">MANAGEMENT</p>

          <button className="nav-item">
            <span className="nav-icon">♙</span>
            Customers
          </button>

          <button className="nav-item">
            <span className="nav-icon">▥</span>
            Reports
          </button>
        </div>

        <div className="sidebar-bottom">
          <div className="help-card">
            <div className="help-icon">?</div>
            <strong>Need help?</strong>
            <p>Check our help center for guidance.</p>
            <button>Visit help center →</button>
          </div>

          <div className="profile">
            <div className="avatar">SP</div>
            <div className="profile-info">
              <strong>Support Admin</strong>
              <span>Administrator</span>
            </div>
            <span className="profile-menu">···</span>
          </div>
        </div>
      </aside>

      <main className="main-content">

          {/* Ticket Details Modal */}
          {selectedTicket && (
            <div
              className="modal-overlay"
              onClick={() => setSelectedTicket(null)}
            >
              <div
                className="ticket-modal details-modal"
                onClick={(event) => event.stopPropagation()}
              >
                <div className="modal-header">
                  <div>
                    <h2>Ticket details</h2>
                    <p>
                      TKT-{String(selectedTicket.id).padStart(4, '0')}
                    </p>
                  </div>

                  <button
                    type="button"
                    className="modal-close"
                    onClick={() => setSelectedTicket(null)}
                    aria-label="Close ticket details"
                  >
                    ×
                  </button>
                </div>

                <div className="ticket-details-content">
                  <div className="details-field">
                    <span>Ticket title</span>
                    <strong>{selectedTicket.title}</strong>
                  </div>

                  <div className="details-field">
                    <span>Description</span>
                    <p>
                      {selectedTicket.description || 'No description available.'}
                    </p>
                  </div>

                  <div className="details-grid">
                    <div className="details-field">
                      <span>Category</span>
                      <strong>{selectedTicket.category}</strong>
                    </div>

                    <div className="details-field">
                      <span>Priority</span>
                      <strong>{selectedTicket.priority}</strong>
                    </div>

                    <div className="details-field">
                      <span>Status</span>
                      <strong>{selectedTicket.status?.replace('_', ' ')}</strong>
                    </div>
                  </div>
                </div>

                <div className="modal-actions">
                  <button
                    type="button"
                    className="cancel-button"
                    onClick={() => setSelectedTicket(null)}
                  >
                    Close
                  </button>

                  <button
                    type="button"
                    className="create-button"
                    onClick={() => {
                      const ticket = selectedTicket
                      setSelectedTicket(null)
                      handleEditClick(ticket)
                    }}
                  >
                    Edit ticket
                  </button>
                </div>
              </div>
            </div>
          )}

          {/* Edit Ticket Modal */}
          {editingTicket && (
            <div className="modal-overlay">
              <div className="ticket-modal">
                <div className="modal-header">
                  <div>
                    <h2>Edit ticket</h2>
                    <p>
                      Update ticket TKT-
                      {String(editingTicket.id).padStart(4, '0')}.
                    </p>
                  </div>

                  <button
                    type="button"
                    className="modal-close"
                    onClick={() => setEditingTicket(null)}
                    aria-label="Close edit form"
                    disabled={editSubmitting}
                  >
                    ×
                  </button>
                </div>

                <form onSubmit={handleUpdateTicket}>
                  <label>
                    Ticket title
                    <input
                      name="title"
                      value={editingTicket.title}
                      onChange={(event) =>
                        setEditingTicket((previous) => ({
                          ...previous,
                          title: event.target.value,
                        }))
                      }
                      placeholder="Enter ticket title"
                      required
                      maxLength={150}
                    />
                  </label>

                  <label>
                    Description
                    <textarea
                      name="description"
                      value={editingTicket.description}
                      onChange={(event) =>
                        setEditingTicket((previous) => ({
                          ...previous,
                          description: event.target.value,
                        }))
                      }
                      placeholder="Describe the customer's issue"
                      rows={4}
                      maxLength={255}
                      required
                    />
                  </label>

                  <div className="form-row">
                    <label>
                      Priority
                      <select
                        value={editingTicket.priority}
                        onChange={(event) =>
                          setEditingTicket((previous) => ({
                            ...previous,
                            priority: event.target.value,
                          }))
                        }
                      >
                        <option value="LOW">Low</option>
                        <option value="MEDIUM">Medium</option>
                        <option value="HIGH">High</option>
                        <option value="CRITICAL">Critical</option>
                      </select>
                    </label>

                    <label>
                      Category
                      <select
                        value={editingTicket.category}
                        onChange={(event) =>
                          setEditingTicket((previous) => ({
                            ...previous,
                            category: event.target.value,
                          }))
                        }
                      >
                        <option value="ACCOUNT">Account</option>
                        <option value="BILLING">Billing</option>
                        <option value="GENERAL">General</option>
                        <option value="TECHNICAL">Technical</option>
                      </select>
                    </label>
                  </div>

                  {editError && (
                    <p className="form-error">{editError}</p>
                  )}

                  <div className="modal-actions">
                    <button
                      type="button"
                      className="cancel-button"
                      onClick={() => setEditingTicket(null)}
                      disabled={editSubmitting}
                    >
                      Cancel
                    </button>

                    <button
                      type="submit"
                      className="create-button"
                      disabled={editSubmitting}
                    >
                      {editSubmitting ? 'Saving...' : 'Save changes'}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          )}

        {/* Create Ticket Modal */}
        {showCreateForm && (
          <div className="modal-overlay">
            <div className="ticket-modal">
              <div className="modal-header">
                <div>
                  <h2>Create ticket</h2>
                  <p>Add a new customer support request.</p>
                </div>

                <button
                  type="button"
                  className="modal-close"
                  onClick={() => setShowCreateForm(false)}
                  aria-label="Close form"
                >
                  ×
                </button>
              </div>

              <form onSubmit={handleCreateTicket}>
                <label>
                  Ticket title
                  <input
                    name="title"
                    value={formData.title}
                    onChange={handleFormChange}
                    placeholder="Enter ticket title"
                    required
                    maxLength={150}
                  />
                </label>

                <label>
                  Description
                  <textarea
                    name="description"
                    value={formData.description}
                    onChange={handleFormChange}
                    placeholder="Describe the customer's issue"
                    rows={4}
                    required
                  />
                </label>

                <div className="form-row">
                  <label>
                    Priority
                    <select
                      name="priority"
                      value={formData.priority}
                      onChange={handleFormChange}
                    >
                      <option value="LOW">Low</option>
                      <option value="MEDIUM">Medium</option>
                      <option value="HIGH">High</option>
                      <option value="CRITICAL">Critical</option>
                    </select>
                  </label>

                  <label>
                    Category
                    <select
                      name="category"
                      value={formData.category}
                      onChange={handleFormChange}
                    >
                      <option value="ACCOUNT">Account</option>
                      <option value="BILLING">Billing</option>
                      <option value="GENERAL">General</option>
                      <option value="TECHNICAL">Technical</option>
                    </select>
                  </label>
                </div>

                {createError && (
                  <p className="form-error">{createError}</p>
                )}

                <div className="modal-actions">
                  <button
                    type="button"
                    className="cancel-button"
                    onClick={() => setShowCreateForm(false)}
                    disabled={submitting}
                  >
                    Cancel
                  </button>

                  <button
                    type="submit"
                    className="create-button"
                    disabled={submitting}
                  >
                    {submitting ? 'Creating...' : 'Create ticket'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        )}

        <header className="topbar">
          <div className="breadcrumb">
            Workspace <span>/</span> Dashboard
          </div>

          <div className="topbar-right">
            <span className="today-label">{today}</span>
            <button
              className="notification-button"
              aria-label="Notifications"
            >
              ♧
            </button>
            <div className="top-avatar">SP</div>
          </div>
        </header>

        <div className="dashboard-content">
          <section className="welcome-section">
            <div>
              <p className="eyebrow">OVERVIEW</p>
              <h1>Good morning, Admin 👋</h1>
              <p className="welcome-subtitle">
                Here's what's happening with your support tickets today.
              </p>
            </div>

            <button
              className="create-button"
              onClick={() => {
                setCreateError('')
                setShowCreateForm(true)
              }}
            >
              <span>＋</span> Create ticket
            </button>
          </section>

          <section className="stats-grid">
            <div className="stat-card">
              <div className="stat-top">
                <span>Total tickets</span>
                <span className="stat-icon blue">▤</span>
              </div>
              <strong className="stat-number">
                {loading ? '...' : totalElements}
              </strong>
              <p className="stat-description">All support requests</p>
            </div>

            <div className="stat-card">
              <div className="stat-top">
                <span>Open on this page</span>
                <span className="stat-icon orange">◷</span>
              </div>
              <strong className="stat-number">
                {loading ? '...' : openCount}
              </strong>
              <p className="stat-description">On current page</p>
            </div>

            <div className="stat-card">
              <div className="stat-top">
                <span>In progress on this page</span>
                <span className="stat-icon purple">↻</span>
              </div>
              <strong className="stat-number">
                {loading ? '...' : progressCount}
              </strong>
              <p className="stat-description">On current page</p>
            </div>

            <div className="stat-card">
              <div className="stat-top">
                <span>Resolved on this page</span>
                <span className="stat-icon green">✓</span>
              </div>
              <strong className="stat-number">
                {loading ? '...' : resolvedCount}
              </strong>
              <p className="stat-description">On current page</p>
            </div>
          </section>

          <section className="tickets-section">
            <div className="tickets-heading">
              <div>
                <h2>Recent tickets</h2>
                <p>
                  Track and manage your customer support requests.
                </p>
              </div>

              <button className="view-all-button">
                View all tickets →
              </button>
            </div>

            <div className="table-toolbar">
              <div className="search-box">
                <span>⌕</span>
                <input
                  type="text"
                  placeholder="Search tickets..."
                  value={search}
                  onChange={(event) => {
                    setSearch(event.target.value)
                    setPage(0)
                  }}
                />
              </div>

              <div className="filter-buttons">
                {[
                  'ALL',
                  'OPEN',
                  'IN_PROGRESS',
                  'RESOLVED',
                  'CLOSED',
                ].map((filter) => (
                  <button
                    key={filter}
                    className={
                      activeFilter === filter
                        ? 'filter-button selected'
                        : 'filter-button'
                    }
                    onClick={() => {
                      setActiveFilter(filter)
                      setPage(0)
                    }}
                  >
                    {filter === 'IN_PROGRESS'
                      ? 'In progress'
                      : filter.charAt(0) +
                        filter.slice(1).toLowerCase()}
                  </button>
                ))}
              </div>
            </div>

            {error && (
              <div className="empty-state">
                <strong>Unable to load tickets</strong>
                <p>{error}</p>
                <p>Check that your Spring Boot backend is running.</p>
              </div>
            )}

            {loading && (
              <div className="empty-state">
                <strong>Loading tickets...</strong>
                <p>Please wait while we connect to the backend.</p>
              </div>
            )}

            {!loading && !error && (
              <>
                {deleteError && (
                  <p className="form-error">{deleteError}</p>
                )}
                <div className="table-wrapper">
                  <table className="tickets-table">
                    <thead>
                      <tr>
                        <th>TICKET</th>
                        <th>DESCRIPTION</th>
                        <th>CATEGORY</th>
                        <th>PRIORITY</th>
                        <th>STATUS</th>
                        <th>ACTION</th>
                      </tr>
                    </thead>

                    <tbody>
                      {tickets.map((ticket) => (
                        <tr key={ticket.id}>
                          <td>
                            <button
                              type="button"
                              className="ticket-title-button"
                              onClick={() => handleViewDetails(ticket)}
                            >
                              <span className="ticket-title">
                                {ticket.title}
                              </span>

                              <span className="ticket-id">
                                TKT-{String(ticket.id).padStart(4, '0')}
                              </span>
                            </button>
                          </td>

                          <td>{ticket.description || '—'}</td>
                          <td>{ticket.category}</td>

                          <td>
                            <span
                              className={`priority-badge ${ticket.priority.toLowerCase()}`}
                            >
                              <span className="priority-dot"></span>
                              {ticket.priority}
                            </span>
                          </td>

                          <td>
                            <select
                              className="status-update-select"
                              value={ticket.status}
                              disabled={updatingTicketId === ticket.id}
                              onChange={(event) =>
                                handleStatusChange(ticket.id, event.target.value)
                              }
                              aria-label={`Update status for ticket ${ticket.id}`}
                            >
                              <option value="OPEN">Open</option>
                              <option value="IN_PROGRESS">In Progress</option>
                              <option value="RESOLVED">Resolved</option>
                              <option value="CLOSED">Closed</option>
                            </select>

                            {updatingTicketId === ticket.id && (
                              <small>Updating...</small>
                            )}

                            {statusUpdateError && updatingTicketId === null && (
                              <small className="form-error">{statusUpdateError}</small>
                            )}
                          </td>

                          <td>
                            <div className="ticket-actions">
                              <button
                                type="button"
                                className="edit-ticket-button"
                                onClick={() => handleEditClick(ticket)}
                                disabled={editSubmitting || deletingTicketId === ticket.id}
                              >
                                Edit
                              </button>

                              <button
                                type="button"
                                className="delete-ticket-button"
                                onClick={() => handleDeleteTicket(ticket.id)}
                                disabled={deletingTicketId === ticket.id || editSubmitting}
                              >
                                {deletingTicketId === ticket.id ? 'Deleting...' : 'Delete'}
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>

                  {tickets.length === 0 && (
                    <div className="empty-state">
                      <span>⌕</span>
                      <strong>No tickets found</strong>
                      <p>
                        Try another search term or status filter.
                      </p>
                    </div>
                  )}
                </div>

                <div className="table-footer">
                  <span>
                    Showing {totalElements === 0 ? 0 : page * pageSize + 1}
                    –{page * pageSize + tickets.length} of {totalElements} matching tickets
                  </span>

                  <div className="pagination-controls">
                    <label className="page-size-control">
                      Rows:
                      <select
                        value={pageSize}
                        onChange={(event) => {
                          setPageSize(Number(event.target.value))
                          setPage(0)
                        }}
                      >
                        <option value={5}>5</option>
                        <option value={10}>10</option>
                        <option value={20}>20</option>
                      </select>
                    </label>

                    <span className="page-indicator">
                      Page {totalPages === 0 ? 0 : page + 1} of {totalPages}
                    </span>

                    <button
                      className="pagination-button"
                      disabled={page === 0 || loading}
                      onClick={() => setPage((previous) => previous - 1)}
                    >
                      Previous
                    </button>

                    <button
                      className="pagination-button"
                      disabled={page >= totalPages - 1 || loading || totalPages === 0}
                      onClick={() => setPage((previous) => previous + 1)}
                    >
                      Next
                    </button>
                  </div>
                </div>
              </>
            )}
          </section>

          <footer className="dashboard-footer">
            <span>© 2026 SupportIQ</span>
            <span>Customer support, made simpler.</span>
          </footer>
        </div>
      </main>
    </div>
  )
}

export default App
