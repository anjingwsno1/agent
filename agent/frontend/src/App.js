import React, { useState } from 'react';
import axios from 'axios';

function App() {
  const [req, setReq] = useState('');
  const [res, setRes] = useState(null);
  const [trace, setTrace] = useState(null);

  const run = async () => {
    const result = await axios.post('http://localhost:8080/agent/run', { userRequest: req });
    setRes(result.data);
    const traceData = await axios.get('http://localhost:8080/agent/traces/' + result.data.traceId);
    setTrace(traceData.data);
  };

  return (
      <div style={{ padding: 40, maxWidth: 900, margin: '0 auto' }}>
        <h2>AI Agent Task Runner</h2>
        <textarea
            rows={4} cols={80}
            value={req}
            onChange={e => setReq(e.target.value)}
            placeholder="Example: Please check invoice INV-1001"
        />
        <br/>
        <button onClick={run} style={{ marginTop:10, padding:10 }}>Run Agent</button>

        {res && (
            <div style={{ marginTop:20 }}>
              <h3>Final Answer</h3>
              <p>{res.finalAnswer}</p>
            </div>
        )}

        {trace && (
            <div style={{ marginTop:20 }}>
              <h3>Execution Trace</h3>
              <pre style={{ background:'#f5f5f5', padding:10 }}>
            {JSON.stringify(trace, null, 2)}
          </pre>
            </div>
        )}
      </div>
  );
}

export default App;