const BACKEND_URL = process.env.BACKEND_URL || 'http://localhost:8080';
const EMAIL = 'test@example.com';
const PASSWORD = 'password123';
const NAME = 'Test User';

async function seed() {
  console.log(`Starting event seeding to ${BACKEND_URL}...`);

  let token = '';

  // 1. Try to login
  try {
    console.log(`Attempting login for ${EMAIL}...`);
    const res = await fetch(`${BACKEND_URL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: EMAIL, password: PASSWORD })
    });

    if (res.ok) {
      const data = await res.json();
      token = data.token;
      console.log('Login successful.');
    } else {
      console.log('Login failed, attempting registration...');
      // 2. Register if login failed
      const regRes = await fetch(`${BACKEND_URL}/api/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: EMAIL, password: PASSWORD, name: NAME })
      });

      if (regRes.ok) {
        const regData = await regRes.json();
        token = regData.token;
        console.log('Registration successful.');
      } else {
        const errorText = await regRes.text();
        console.error('Registration failed:', errorText);
        process.exit(1);
      }
    }
  } catch (err) {
    console.error('Failed to connect to backend:', err.message);
    process.exit(1);
  }

  // 3. Generate events
  console.log('Generating seed events...');
  const eventTypes = ['PAGE_VIEW', 'CLICK', 'CUSTOM'];
  const pages = ['/home', '/dashboard', '/profile', '/settings', '/analytics/charts', '/help'];
  const browsers = ['Chrome', 'Firefox', 'Safari', 'Edge'];
  const osList = ['macOS', 'Windows', 'Linux', 'iOS', 'Android'];

  const now = new Date();
  const events = [];

  // Generate events spread over the last 7 days
  for (let i = 0; i < 7; i++) {
    const dayDate = new Date(now.getTime() - i * 24 * 60 * 60 * 1000);
    const numEvents = Math.floor(Math.random() * 11) + 10; // 10 to 20 events per day

    for (let j = 0; j < numEvents; j++) {
      const hour = Math.floor(Math.random() * 24);
      const minutes = Math.floor(Math.random() * 60);
      const eventDate = new Date(dayDate);
      eventDate.setHours(hour, minutes, 0, 0);

      const eventType = eventTypes[Math.floor(Math.random() * eventTypes.length)];
      const page = pages[Math.floor(Math.random() * pages.length)];
      const browser = browsers[Math.floor(Math.random() * browsers.length)];
      const os = osList[Math.floor(Math.random() * osList.length)];

      const metadata = {
        browser,
        os,
        duration_ms: eventType === 'PAGE_VIEW' ? Math.floor(Math.random() * 120000) + 5000 : null,
        button_id: eventType === 'CLICK' ? `btn_${Math.floor(Math.random() * 10)}` : null
      };

      events.push({
        eventType,
        page,
        metadata,
        timestamp: eventDate.toISOString().split('.')[0] // formatting to yyyy-MM-ddTHH:mm:ss
      });
    }
  }

  events.sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp));

  console.log(`Sending ${events.length} events to database...`);
  let successCount = 0;

  for (const event of events) {
    try {
      const res = await fetch(`${BACKEND_URL}/api/events`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(event)
      });

      if (res.ok) {
        successCount++;
      } else {
        console.warn(`Failed to ingest event:`, await res.text());
      }
    } catch (err) {
      console.warn(`Error ingesting event:`, err.message);
    }
  }

  console.log(`Seeding complete. Successfully ingested ${successCount}/${events.length} events.`);
}

seed();
