import { useState, useEffect } from 'react'
import axios from 'axios'

const API_URL = 'http://localhost:8080/api/offices'

export default function OfficeList() {
const[offices, setOffices] = useState([]);
const [search,setSearch] = useState("");

const loadOffices = () => {
    axios.get(API_URL)
    .then((res) => setOffices(res.data))
    .catch(() => alert("Error loading offices"));

};

useEffect(() => { loadOffices(); }, []);
const handleDelete = (officeNumber) => {
    if(!window.confirm("Are you sure you want to delete this office?")) return;
    axios.delete(`${API_URL}/${officeNumber}`)
    .then(() => loadOffices())
    .catch(() => alert("Error deleting office"));
};

const filtered = offices.filter((o) => (o.officeName ?? "").toLowerCase().includes(search.toLowerCase()) || 
String(o.officeNumber).includes(search)
);

return (
    <div className="container">
        <h2>Office List</h2>
        <input
            className="search"
            placeholder="Search by name or number"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
        />

        <table border="1" cellPadding="5" cellSpacing="0">
            <thead>
                <tr>
                    <th>Office Number</th>
                    <th>Office Name</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                {filtered.map((o) => (
                    <tr key={o.officeId}>
                        <td>{o.officeNumber}</td>
                        <td>{o.officeName}</td>
                        <td>
                            <button className="btn btn-edit" disabled>
                                Edit
                            </button>
                            <button className="btn btn-delete" onClick={() => handleDelete(o.officeNumber)}>
                                Delete
                            </button>
                        </td>
                    </tr>
                ))}
                {filtered.length === 0 && (
                    <tr>
                        <td colSpan="3">No offices found</td>
                    </tr>
                )}
            </tbody>
        </table>
    </div>
)
   
}

    