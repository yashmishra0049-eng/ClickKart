import { Component } from 'react'

export default class ErrorBoundary extends Component {
  state = { error: null }
  static getDerivedStateFromError(error) {
    return { error }
  }
  render() {
    if (!this.state.error) return this.props.children
    return (
      <div className="fatal">
        <h1>Something went wrong</h1>
        <p>{this.state.error.message}</p>
        <button className="btn btn-primary" onClick={() => window.location.assign('/')}>
          Back to home
        </button>
      </div>
    )
  }
}
